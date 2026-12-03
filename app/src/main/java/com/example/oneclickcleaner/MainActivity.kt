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

        findViewById<Button>(R.id.btnCleanCache).setOnClickListener {

            if (!isAccessibilityServiceEnabled(
                    this,
                    CacheCleanerService::class.java
                )
            ) {
                Toast.makeText(
                    this,
                    "Aktifkan Layanan Aksesibilitas",
                    Toast.LENGTH_LONG
                ).show()

                startActivity(
                    Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                )

                return@setOnClickListener
            }

            CacheCleanerService.appQueue.clear()
            CacheCleanerService.appQueue.addAll(targetPackages)
            CacheCleanerService.isCleaningActive = true

            val firstPackage =
                CacheCleanerService.appQueue.removeAt(0)

            CacheCleanerService.currentPackage = firstPackage

            Toast.makeText(
                this,
                "Memulai pembersihan cache...",
                Toast.LENGTH_SHORT
            ).show()

            openAppSettings(firstPackage)
        }
    }

    private fun openAppSettings(pkg: String) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:$pkg")
        )

        startActivity(intent)
    }

    private fun isAccessibilityServiceEnabled(
        context: Context,
        service: Class<*>
    ): Boolean {

        val expected =
            context.packageName + "/" + service.name

        val enabled = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        val splitter = TextUtils.SimpleStringSplitter(':')

        splitter.setString(enabled)

        while (splitter.hasNext()) {
            if (splitter.next().equals(
                    expected,
                    ignoreCase = true
                )
            ) {
                return true
            }
        }

        return false
    }
}
