package com.aurora.tradinganalyzer

import android.annotation.SuppressLint
import android.app.Activity
import android.app.DownloadManager
import android.content.*
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.view.ViewGroup
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private val worker = Executors.newSingleThreadExecutor()
    private var downloadId: Long = -1L
    private var receiverRegistered = false
    private val downloads = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L) != downloadId) return
            val manager = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
            val uri = manager.getUriForDownloadedFile(downloadId)
            if (uri != null) installDownloadedApk(uri)
            else notifyPage("Download APK gagal. Silakan coba lagi.")
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 13, 25)
        window.navigationBarColor = android.graphics.Color.rgb(8, 13, 25)
        try {
            webView = WebView(this).apply {
                layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowFileAccess = true
                settings.allowContentAccess = false
                addJavascriptInterface(UpdateBridge(), "AuroraNative")
                webViewClient = WebViewClient()
                webChromeClient = WebChromeClient()
                setBackgroundColor(android.graphics.Color.rgb(8, 13, 25))
                loadUrl("file:///android_asset/index.html")
            }
            setContentView(webView)
        } catch (e: Exception) {
            android.util.Log.e("AURORA", "WebView startup failed", e)
            val message = android.widget.TextView(this).apply {
                text = "AURORA tidak dapat memuat tampilan. Perbarui Android System WebView/Chrome, lalu coba lagi.\n\nDetail: ${e.javaClass.simpleName}"
                textSize = 16f
                setTextColor(android.graphics.Color.WHITE)
                setPadding(32, 48, 32, 32)
            }
            setContentView(message)
        }
    }

    inner class UpdateBridge {
        @JavascriptInterface fun checkForUpdate() {
            worker.execute {
                try {
                    val conn = (URL("https://api.github.com/repos/odz-021/aurora/releases/latest").openConnection() as HttpURLConnection)
                    conn.connectTimeout = 10000; conn.readTimeout = 10000
                    conn.setRequestProperty("Accept", "application/vnd.github+json")
                    conn.setRequestProperty("User-Agent", "AURORA-Android")
                    val httpCode = conn.responseCode
                    if (httpCode == 404) {
                        val payload = JSONObject().put("error", "Belum ada rilis APK resmi di GitHub. Ini bukan masalah koneksi internet.")
                        runOnUiThread { webView.evaluateJavascript("window.auroraUpdateResult && window.auroraUpdateResult($payload)", null) }
                        return@execute
                    }
                    if (httpCode !in 200..299) {
                        val payload = JSONObject().put("error", "GitHub merespons HTTP $httpCode. Coba lagi nanti.")
                        runOnUiThread { webView.evaluateJavascript("window.auroraUpdateResult && window.auroraUpdateResult($payload)", null) }
                        return@execute
                    }
                    val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                    val tag = json.optString("tag_name", "")
                    val assets = json.optJSONArray("assets")
                    var apkUrl = ""
                    if (assets != null) for (i in 0 until assets.length()) {
                        val item = assets.getJSONObject(i)
                        if (item.optString("name").endsWith(".apk", true)) { apkUrl = item.optString("browser_download_url"); break }
                    }
                    val installed = packageManager.getPackageInfo(packageName, 0).versionName ?: "0"
                    val hasUpdate = tag.isNotBlank() && apkUrl.isNotBlank() && compareVersions(tag, installed) > 0
                    val payload = JSONObject().put("available", hasUpdate).put("latest", tag).put("installed", installed).put("url", apkUrl)
                    runOnUiThread { webView.evaluateJavascript("window.auroraUpdateResult && window.auroraUpdateResult($payload)", null) }
                    conn.disconnect()
                } catch (e: Exception) {
                    val payload = JSONObject().put("error", "Pemeriksaan update gagal: ${e.javaClass.simpleName}. Periksa jaringan atau coba lagi.")
                    runOnUiThread { webView.evaluateJavascript("window.auroraUpdateResult && window.auroraUpdateResult($payload)", null) }
                }
            }
        }
        @JavascriptInterface fun downloadAndInstall(url: String) {
            runOnUiThread {
                try {
                    if (!url.startsWith("https://github.com/") && !url.startsWith("https://objects.githubusercontent.com/")) {
                        notifyPage("Alamat unduhan tidak dikenali."); return@runOnUiThread
                    }
                    if (android.os.Build.VERSION.SDK_INT >= 26 && !packageManager.canRequestPackageInstalls()) {
                        startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:$packageName")))
                        notifyPage("Izinkan AURORA memasang update, lalu tekan Download & Pasang lagi.")
                        return@runOnUiThread
                    }
                    if (!receiverRegistered) {
                        if (android.os.Build.VERSION.SDK_INT >= 33) {
                            registerReceiver(downloads, IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE), RECEIVER_NOT_EXPORTED)
                        } else {
                            @Suppress("DEPRECATION")
                            registerReceiver(downloads, IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE))
                        }
                        receiverRegistered = true
                    }
                    val request = DownloadManager.Request(Uri.parse(url))
                        .setTitle("Update AURORA Trading Analyzer")
                        .setDescription("Mengunduh APK terbaru…")
                        .setMimeType("application/vnd.android.package-archive")
                        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                        .setDestinationInExternalFilesDir(this@MainActivity, Environment.DIRECTORY_DOWNLOADS, "aurora-update.apk")
                    val manager = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
                    downloadId = manager.enqueue(request)
                    notifyPage("Unduhan dimulai. Setelah selesai, Android akan menampilkan konfirmasi pemasangan.")
                } catch (e: Exception) { notifyPage("Tidak dapat memulai unduhan APK.") }
            }
        }
    }

    private fun compareVersions(a: String, b: String): Int {
        fun parts(s: String) = s.trimStart('v','V').substringBefore('-').split(".").map { it.toIntOrNull() ?: 0 }
        val x=parts(a); val y=parts(b)
        for (i in 0 until maxOf(x.size,y.size)) {
            val d=(x.getOrElse(i){0}).compareTo(y.getOrElse(i){0})
            if(d!=0) return d
        }
        return 0
    }
    private fun installDownloadedApk(uri: Uri) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            startActivity(intent)
        } catch (e: Exception) { notifyPage("Android tidak dapat membuka pemasang APK.") }
    }
    private fun notifyPage(message: String) {
        if (::webView.isInitialized) webView.post {
            val safe = JSONObject.quote(message)
            webView.evaluateJavascript("window.auroraUpdateMessage && window.auroraUpdateMessage($safe)", null)
        }
    }
    @Deprecated("Deprecated in Android API")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }
    override fun onDestroy() {
        if (receiverRegistered) { try { unregisterReceiver(downloads) } catch (_: Exception) {} }
        worker.shutdownNow()
        if (::webView.isInitialized) webView.destroy()
        super.onDestroy()
    }
}
