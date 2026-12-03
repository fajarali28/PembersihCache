package com.example.oneclickcleaner

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val targetPackages = listOf(
        "com.instagram.android",
        "com.facebook.katana"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnClean = findViewById<Button>(R.id.btnCleanCache)

        btnClean.setOnClickListener {
            if (!isAccessibilityServiceEnabled(this, CacheCleanerService::class.java)) {
                Toast.makeText(this, "Aktifkan Layanan Aksesibilitas terlebih dahulu", Toast.LENGTH_LONG).show()
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            } else {
                startCleaningProcess()
            }
        }
    }

    private fun startCleaningProcess() {
        CacheCleanerService.isCleaningActive = true
        CacheCleanerService.appQueue.clear()
        CacheCleanerService.appQueue.addAll(targetPackages)
        openNextAppSettings()
    }

    private fun openNextAppSettings() {
        if (CacheCleanerService.appQueue.isNotEmpty()) {
            val pkg = CacheCleanerService.appQueue.removeAt(0)
            try {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.parse("package:$pkg")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                startActivity(intent)
            } catch (e: Exception) {
                openNextAppSettings()
            }
        } else {
            CacheCleanerService.isCleaningActive = false
            Toast.makeText(this, "Pembersihan Selesai!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun isAccessibilityServiceEnabled(context: Context, service: Class<*>): Boolean {
        val expectedComponentName = "${context.packageName}/${service.name}"
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        val colonSplitter = TextUtils.SimpleStringSplitter(':')
        colonSplitter.setString(enabledServices)
        while (colonSplitter.hasNext()) {
            val componentName = colonSplitter.next()
            if (componentName.equals(expectedComponentName, ignoreCase = true)) {
                return true
            }
        }
        return false
    }
}
