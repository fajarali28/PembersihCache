package com.example.oneclickcleaner

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast

class CacheCleanerService : AccessibilityService() {

    companion object {
        var isCleaningActive = false
        var currentPackage: String? = null
        val appQueue = mutableListOf<String>()
    }

    private val handler = Handler(Looper.getMainLooper())

    private var currentStep = 0
    private var isProcessing = false

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {

        if (!isCleaningActive || isProcessing) return

        val root = rootInActiveWindow ?: return

        // Tahap 0: Cari menu penyimpanan.
        if (currentStep == 0) {

            val clicked = clickText(
                root,
                listOf(
                    "Penyimpanan",
                    "Storage",
                    "Penyimpanan & cache",
                    "Storage & cache"
                )
            )

            if (clicked) {
                currentStep = 1
                return
            }
        }

        // Tahap 1: Cari tombol hapus cache.
        if (currentStep == 1) {

            val clicked = clickText(
                root,
                listOf(
                    "Hapus cache",
                    "Clear cache",
                    "Bersihkan cache"
                )
            )

            if (clicked) {
                isProcessing = true
                finishCurrentApp()
            }
        }
    }

    private fun clickText(
        root: AccessibilityNodeInfo,
        texts: List<String>
    ): Boolean {

        for (text in texts) {

            val nodes =
                root.findAccessibilityNodeInfosByText(text)

            for (node in nodes) {

                var target: AccessibilityNodeInfo? = node

                while (target != null) {

                    if (target.isClickable) {
                        return target.performAction(
                            AccessibilityNodeInfo.ACTION_CLICK
                        )
                    }

                    target = target.parent
                }
            }
        }

        return false
    }

    private fun finishCurrentApp() {

        handler.postDelayed({

            performGlobalAction(GLOBAL_ACTION_BACK)

            handler.postDelayed({

                currentStep = 0
                isProcessing = false

                openNextApp()

            }, 800)

        }, 500)
    }

    private fun openNextApp() {

        if (!isCleaningActive) return

        if (appQueue.isEmpty()) {

            isCleaningActive = false
            currentPackage = null

            Toast.makeText(
                this,
                "Proses pembersihan selesai",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        val nextPackage = appQueue.removeAt(0)

        currentPackage = nextPackage

        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:$nextPackage")
        )

        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        startActivity(intent)
    }

    override fun onInterrupt() {
        isCleaningActive = false
        handler.removeCallbacksAndMessages(null)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
