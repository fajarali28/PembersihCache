package com.example.oneclickcleaner

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class CacheCleanerService : AccessibilityService() {

    companion object {
        var isCleaningActive = false
        val appQueue = mutableListOf<String>()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!isCleaningActive) return
        val rootNode = rootInActiveWindow ?: return

        val storageClicked = findAndClickNodeByText(rootNode, listOf("Penyimpanan", "Storage", "Penyimpanan & cache"))

        if (!storageClicked) {
            val cacheCleared = findAndClickNodeByText(rootNode, listOf("Hapus cache", "Clear cache", "Bersihkan cache"))
            if (cacheCleared) {
                performGlobalAction(GLOBAL_ACTION_BACK)
                performGlobalAction(GLOBAL_ACTION_BACK)
                isCleaningActive = false
            }
        }
    }

    private fun findAndClickNodeByText(rootNode: AccessibilityNodeInfo, texts: List<String>): Boolean {
        for (text in texts) {
            val nodes = rootNode.findAccessibilityNodeInfosByText(text)
            for (node in nodes) {
                if (node.isClickable) {
                    node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    return true
                } else if (node.parent != null && node.parent.isClickable) {
                    node.parent.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    return true
                }
            }
        }
        return false
    }

    override fun onInterrupt() {}
}
