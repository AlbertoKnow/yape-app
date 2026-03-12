package com.albertoknow.yapealert

import android.content.Context
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

class YapeListenerService : NotificationListenerService() {

    private val client = OkHttpClient()
    private val mediaType = "application/json; charset=utf-8".toMediaType()
    private val serverUrl = "http://10.214.0.239:8000/api/pago"

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != "com.bcp.innovacxion.yapeapp") return

        val prefs = getSharedPreferences("yapealert", Context.MODE_PRIVATE)
        val token = prefs.getString("token", "") ?: ""
        if (token.isEmpty()) return

        val negocio = prefs.getString("negocio", "") ?: ""
        val dispositivo = prefs.getString("dispositivo", "") ?: ""

        val extras = sbn.notification.extras
        val titulo = extras.getString("android.title") ?: ""
        val mensaje = extras.getString("android.text") ?: ""
        val timestamp = System.currentTimeMillis()

        val json = JSONObject().apply {
            put("token", token)
            put("negocio", negocio)
            put("dispositivo", dispositivo)
            put("titulo", titulo)
            put("mensaje", mensaje)
            put("timestamp", timestamp)
        }.toString()

        Thread {
            val body = json.toRequestBody(mediaType)
            val request = Request.Builder()
                .url(serverUrl)
                .post(body)
                .build()

            try {
                client.newCall(request).execute().use { }
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }.start()
    }
}
