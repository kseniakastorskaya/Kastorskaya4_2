package com.example.kastorskaya4_2

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.net.http.SslError
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {

    private lateinit var btnSequential: Button
    private lateinit var btnParallel: Button
    private lateinit var btnLoadImage: Button
    private lateinit var webView: WebView

    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnSequential = findViewById(R.id.btnSequential)
        btnParallel = findViewById(R.id.btnParallel)
        btnLoadImage = findViewById(R.id.btnLoadImage)
        webView = findViewById(R.id.webView)

        webView.settings.apply {
            javaScriptEnabled = true
            loadWithOverviewMode = true
            useWideViewPort = true
            mediaPlaybackRequiresUserGesture = true
            domStorageEnabled = true
        }

        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = object : WebViewClient() {
            override fun onReceivedSslError(
                view: WebView?,
                handler: SslErrorHandler?,
                error: SslError?
            ) {
                handler?.proceed()
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                btnLoadImage.isEnabled = true
                btnLoadImage.text = "Загрузить"
            }
        }

        btnSequential.setOnClickListener { startSequentialTasks() }
        btnParallel.setOnClickListener { startParallelTasks() }
        btnLoadImage.setOnClickListener { loadRandomDogContent() }
    }

    private fun startSequentialTasks() {
        val work1 = OneTimeWorkRequest.Builder(MyWorker1::class.java).build()
        val work2 = OneTimeWorkRequest.Builder(MyWorker2::class.java).build()
        val work3 = OneTimeWorkRequest.Builder(MyWorker3::class.java).build()

        WorkManager.getInstance(this)
            .beginWith(work1)
            .then(work2)
            .then(work3)
            .enqueue()

        Toast.makeText(this, "3 задачи последовательно", Toast.LENGTH_SHORT).show()
    }

    private fun startParallelTasks() {
        val work1 = OneTimeWorkRequest.Builder(MyWorker1::class.java).build()
        val work2 = OneTimeWorkRequest.Builder(MyWorker2::class.java).build()

        WorkManager.getInstance(this)
            .enqueue(listOf(work1, work2))

        Toast.makeText(this, "2 задачи параллельно", Toast.LENGTH_SHORT).show()
    }

    private fun loadRandomDogContent() {
        btnLoadImage.isEnabled = false
        btnLoadImage.text = "Загрузка..."
        webView.visibility = View.GONE

        Thread {
            try {
                val url = URL("https://random.dog/woof.json")
                val connection = url.openConnection() as HttpURLConnection
                connection.connectTimeout = 10000
                connection.readTimeout = 10000

                if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                    val response = connection.inputStream.bufferedReader().use { it.readText() }
                    val contentUrl = JSONObject(response).getString("url")

                    Log.d("DOG_API", "URL: $contentUrl")

                    handler.post {
                        webView.visibility = View.VISIBLE
                        webView.loadUrl(contentUrl)
                    }
                }
                connection.disconnect()

            } catch (e: Exception) {
                Log.e("DOG_API", "Ошибка", e)
                handler.post {
                    btnLoadImage.isEnabled = true
                    btnLoadImage.text = "Загрузить"
                    Toast.makeText(this, "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }
}