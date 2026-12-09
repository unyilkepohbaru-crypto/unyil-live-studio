
package com.unyil.livestudio

import android.app.Activity
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var statusText: TextView
    private lateinit var projectionManager: MediaProjectionManager

    companion object {
        private const val REQUEST_SCREEN_CAPTURE = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        projectionManager =
            getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 30, 24, 30)
            setBackgroundColor(Color.rgb(16, 24, 39))
        }

        val title = TextView(this).apply {
            text = "UNYIL LIVE STUDIO"
            textSize = 27f
            setTextColor(Color.rgb(56, 189, 248))
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "LIVE CAMERA • LIVE SCREEN"
            textSize = 14f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        statusText = TextView(this).apply {
            text = "Status: Siap digunakan"
            textSize = 16f
            setTextColor(Color.rgb(74, 222, 128))
            gravity = Gravity.CENTER
            setPadding(0, 35, 0, 25)
        }

        val screenButton = Button(this).apply {
            text = "BAGIKAN LAYAR HP"
            setOnClickListener {
                val intent = projectionManager.createScreenCaptureIntent()
                startActivityForResult(intent, REQUEST_SCREEN_CAPTURE)
            }
        }

        val cameraButton = Button(this).apply {
            text = "MODE KAMERA"
            setOnClickListener {
                statusText.text = "Mode kamera akan dibuat pada tahap berikutnya"
            }
        }

        val guestButton = Button(this).apply {
            text = "MULTI GUEST"
            setOnClickListener {
                statusText.text = "Fitur tamu akan dibuat pada tahap berikutnya"
            }
        }

        val liveButton = Button(this).apply {
            text = "PENGATURAN LIVE"
            setOnClickListener {
                statusText.text = "Koneksi LIVE RTMP belum diaktifkan"
            }
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(statusText)

        layout.addView(screenButton, buttonParams())
        layout.addView(cameraButton, buttonParams())
        layout.addView(guestButton, buttonParams())
        layout.addView(liveButton, buttonParams())

        setContentView(layout)
    }

    private fun buttonParams(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(0, 8, 0, 8)
        }
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: android.content.Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_SCREEN_CAPTURE) {
            if (resultCode == RESULT_OK && data != null) {
                statusText.text =
                    "Izin berbagi layar berhasil diberikan"
            } else {
                statusText.text =
                    "Izin berbagi layar dibatalkan"
            }
        }
    }
}

