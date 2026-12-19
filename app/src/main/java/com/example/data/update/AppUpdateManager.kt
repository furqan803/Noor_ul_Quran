package com.example.data.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val versionName: String,
    val tagName: String,
    val releaseNotes: String,
    val apkDownloadUrl: String,
    val apkSizeBytes: Long,
    val htmlUrl: String
)

sealed interface UpdateUiState {
    data object Idle : UpdateUiState
    data object Checking : UpdateUiState
    data class UpToDate(val currentVersion: String) : UpdateUiState
    data class Available(val release: ReleaseInfo) : UpdateUiState
    data class Downloading(
        val release: ReleaseInfo,
        val bytesDownloaded: Long,
        val totalBytes: Long
    ) : UpdateUiState {
        val progress: Float
            get() = if (totalBytes > 0L) (bytesDownloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
    }
    data class ReadyToInstall(val release: ReleaseInfo, val apkFile: File) : UpdateUiState
    data class Error(val message: String, val release: ReleaseInfo? = null) : UpdateUiState
}

class AppUpdateManager(context: Context) {

    private val appContext = context.applicationContext

    private val _state = MutableStateFlow<UpdateUiState>(UpdateUiState.Idle)
    val state: StateFlow<UpdateUiState> = _state.asStateFlow()

    val currentVersionName: String
        get() = BuildConfig.VERSION_NAME

    val currentVersionCode: Int
        get() = BuildConfig.VERSION_CODE

    val configuredRepo: String
        get() = BuildConfig.GITHUB_REPO.trim()

    suspend fun checkForUpdates(silentIfUpToDateOrError: Boolean = false) {
        val repo = configuredRepo
        if (repo.isBlank() || !repo.contains('/')) {
            if (!silentIfUpToDateOrError) {
                _state.value = UpdateUiState.Error(
                    "GitHub repository is not linked yet. Push to GitHub to enable one-tap in-app updates."
                )
            }
            return
        }

        if (!silentIfUpToDateOrError) {
            _state.value = UpdateUiState.Checking
        }

        val result = withContext(Dispatchers.IO) {
            fetchLatestRelease(repo)
        }

        result.fold(
            onSuccess = { release ->
                if (release == null) {
                    if (!silentIfUpToDateOrError) {
                        _state.value = UpdateUiState.UpToDate(currentVersionName)
                    }
                } else if (isRemoteNewer(release.versionName, currentVersionName)) {
                    _state.value = UpdateUiState.Available(release)
                } else if (!silentIfUpToDateOrError) {
                    _state.value = UpdateUiState.UpToDate(currentVersionName)
                }
            },
            onFailure = { err ->
                if (!silentIfUpToDateOrError) {
                    _state.value = UpdateUiState.Error(
                        err.localizedMessage ?: "Unable to check for updates. Check your internet connection."
                    )
                }
            }
        )
    }

    suspend fun downloadUpdate(release: ReleaseInfo) {
        _state.value = UpdateUiState.Downloading(release, 0L, release.apkSizeBytes)
        val result = withContext(Dispatchers.IO) {
            try {
                val updatesDir = File(appContext.cacheDir, "updates").apply { mkdirs() }
                // Clean old cached APKs
                updatesDir.listFiles()?.forEach { it.delete() }

                val tempFile = File(updatesDir, "noor-ul-quran-update.apk.tmp")
                val finalFile = File(updatesDir, "noor-ul-quran-${release.versionName}.apk")

                val conn = openRedirectableConnection(release.apkDownloadUrl)
                val total = conn.contentLengthLong.takeIf { it > 0 } ?: release.apkSizeBytes
                var downloaded = 0L

                conn.inputStream.use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var lastEmit = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val now = System.currentTimeMillis()
                            if (now - lastEmit >= 120L || downloaded == total) {
                                lastEmit = now
                                _state.value = UpdateUiState.Downloading(release, downloaded, total)
                            }
                        }
                        output.flush()
                    }
                }

                // Verify APK magic header (ZIP: PK 0x03 0x04)
                val validZip = FileInputStream(tempFile).use { fis ->
                    val hdr = ByteArray(4)
                    fis.read(hdr) == 4 &&
                        hdr[0] == 0x50.toByte() &&
                        hdr[1] == 0x4B.toByte() &&
                        hdr[2] == 0x03.toByte() &&
                        hdr[3] == 0x04.toByte()
                }
                if (!validZip) {
                    tempFile.delete()
                    return@withContext Result.failure<File>(IllegalStateException("Downloaded file is not a valid APK."))
                }

                if (finalFile.exists()) finalFile.delete()
                if (!tempFile.renameTo(finalFile)) {
                    tempFile.copyTo(finalFile, overwrite = true)
                    tempFile.delete()
                }
                Result.success(finalFile)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        result.fold(
            onSuccess = { apkFile ->
                _state.value = UpdateUiState.ReadyToInstall(release, apkFile)
            },
            onFailure = { err ->
                _state.value = UpdateUiState.Error(
                    message = err.localizedMessage ?: "Download failed. Please try again.",
                    release = release
                )
            }
        )
    }

    fun canInstallPackages(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            appContext.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun buildInstallPermissionIntent(): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${appContext.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } else {
            Intent(Settings.ACTION_SECURITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun buildInstallApkIntent(apkFile: File): Intent {
        val apkUri = FileProvider.getUriForFile(
            appContext,
            "${appContext.packageName}.fileprovider",
            apkFile
        )
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun resetState() {
        _state.value = UpdateUiState.Idle
    }

    private fun fetchLatestRelease(repo: String): Result<ReleaseInfo?> {
        return try {
            val url = URL("https://api.github.com/repos/$repo/releases/latest")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 12_000
                readTimeout = 12_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "NoorUlQuran-Android/${BuildConfig.VERSION_NAME}")
            }
            val code = conn.responseCode
            if (code == 404) {
                return Result.success(null)
            }
            if (code !in 200..299) {
                return Result.failure(IllegalStateException("GitHub API returned HTTP $code"))
            }
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val json = JSONObject(body)
            val tagName = json.optString("tag_name").trim()
            val versionName = normalizeVersion(tagName)
            val releaseNotes = json.optString("body").trim()
            val htmlUrl = json.optString("html_url").trim()

            var apkUrl = ""
            var apkSize = 0L
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    val name = asset.optString("name")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        apkUrl = asset.optString("browser_download_url")
                        apkSize = asset.optLong("size", 0L)
                        break
                    }
                }
            }

            if (versionName.isBlank() || apkUrl.isBlank()) {
                return Result.success(null)
            }

            Result.success(
                ReleaseInfo(
                    versionName = versionName,
                    tagName = tagName,
                    releaseNotes = releaseNotes.ifBlank { "Bug fixes and improvements." },
                    apkDownloadUrl = apkUrl,
                    apkSizeBytes = apkSize,
                    htmlUrl = htmlUrl
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun openRedirectableConnection(initialUrl: String): HttpURLConnection {
        var currentUrl = initialUrl
        repeat(6) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 15_000
                readTimeout = 30_000
                setRequestProperty("User-Agent", "NoorUlQuran-Android/${BuildConfig.VERSION_NAME}")
            }
            val code = conn.responseCode
            if (code in 300..399) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) {
                    throw IllegalStateException("Redirect missing Location header")
                }
                currentUrl = URL(URL(currentUrl), location).toString()
            } else if (code in 200..299) {
                return conn
            } else {
                conn.disconnect()
                throw IllegalStateException("Download failed with HTTP $code")
            }
        }
        throw IllegalStateException("Too many redirects while downloading APK")
    }

    companion object {
        internal fun normalizeVersion(raw: String): String =
            raw.trim().removePrefix("v").removePrefix("V")

        internal fun isRemoteNewer(remoteVersion: String, localVersion: String): Boolean {
            val rParts = normalizeVersion(remoteVersion)
                .substringBefore('-')
                .split('.')
                .map { it.toIntOrNull() ?: 0 }
            val lParts = normalizeVersion(localVersion)
                .substringBefore('-')
                .split('.')
                .map { it.toIntOrNull() ?: 0 }

            val maxLen = maxOf(rParts.size, lParts.size)
            for (i in 0 until maxLen) {
                val r = rParts.getOrElse(i) { 0 }
                val l = lParts.getOrElse(i) { 0 }
                if (r > l) return true
                if (r < l) return false
            }
            return false
        }

        @Volatile
        private var INSTANCE: AppUpdateManager? = null

        fun getInstance(context: Context): AppUpdateManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AppUpdateManager(context).also { INSTANCE = it }
            }
        }
    }
}
