
package com.unyil.livestudio

import android.app.Activity
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import android.net.Uri

class MainActivity : Activity() {

    private lateinit var statusText: TextView
    private lateinit var videoView: VideoView
    private lateinit var imageView: ImageView
    private lateinit var projectionManager: MediaProjectionManager

    companion object {
        private const val REQUEST_SCREEN = 1001
        private const val REQUEST_VIDEO = 1002
        private const val REQUEST_IMAGE = 1003
    }

    private val bg = Color.rgb(16, 24, 39)
    private val panel = Color.rgb(30, 41, 59)
    private val blue = Color.rgb(14, 165, 233)
    private val green = Color.rgb(34, 197, 94)
    private val white = Color.WHITE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        projectionManager =
            getSystemService(MEDIA_PROJECTION_SERVICE)
                as MediaProjectionManager

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 6, 12, 8)
            setBackgroundColor(bg)
        }

        val header = TextView(this).apply {
            text = "UNYIL LIVE STUDIO"
            textSize = 23f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(56, 189, 248))
            setPadding(0, 4, 0, 4)
        }

        root.addView(header)

        val workspace = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        // PANEL PREVIEW KIRI

        val leftPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(5, 5, 8, 5)
            setBackgroundColor(panel)
        }

        val previewTitle = makeText("PREVIEW LIVE", 16f)

        val preview = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
        }

        videoView = VideoView(this).apply {
            visibility = View.GONE
        }

        imageView = ImageView(this).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            visibility = View.GONE
        }

        preview.addView(videoView,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            ))

        preview.addView(imageView,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            ))

        leftPanel.addView(previewTitle)

        leftPanel.addView(preview,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            ))

        statusText = makeText("● SIAP DIGUNAKAN", 13f).apply {
            setTextColor(green)
        }

        leftPanel.addView(statusText)

        // PANEL KONTROL KANAN

        val rightScroll = ScrollView(this).apply {
            setBackgroundColor(panel)
        }

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(10, 5, 10, 5)
        }

        controls.addView(makeText("SUMBER MEDIA", 15f))

        controls.addView(makeButton("PILIH VIDEO") {
            pickVideo()
        })

        controls.addView(makeButton("PILIH FOTO") {
            pickImage()
        })

        controls.addView(makeText("KONTROL VIDEO", 15f))

        controls.addView(makeButton("PUTAR VIDEO") {
            videoView.start()
            statusText.text = "● VIDEO DIPUTAR"
        })

        controls.addView(makeButton("JEDA VIDEO") {
            videoView.pause()
            statusText.text = "● VIDEO DIJEDA"
        })

        controls.addView(makeButton("BERSIHKAN PREVIEW") {
            videoView.stopPlayback()
            videoView.visibility = View.GONE
            imageView.setImageURI(null)
            imageView.visibility = View.GONE
            statusText.text = "● PREVIEW KOSONG"
        })

        controls.addView(makeText("KAMERA", 15f))

        controls.addView(makeButton("KAMERA HP") {
            statusText.text =
                "Kamera HP akan diaktifkan pada tahap berikutnya"
        })

        controls.addView(makeButton("KAMERA USB") {
            statusText.text =
                "Kamera USB UVC belum diaktifkan"
        })

        controls.addView(makeText("PENGATURAN LIVE", 15f))

        controls.addView(makeButton("BAGIKAN LAYAR HP") {
            val intent =
                projectionManager.createScreenCaptureIntent()
            startActivityForResult(intent, REQUEST_SCREEN)
        })

        controls.addView(makeButton("PENGATURAN AUDIO") {
            statusText.text =
                "Pengaturan audio akan dibuat berikutnya"
        })

        controls.addView(makeButton("MULAI LIVE") {
            statusText.text =
                "Koneksi TikTok belum tersedia"
        })

        controls.addView(makeButton("MULTI GUEST") {
            statusText.text =
                "Multi Guest memerlukan integrasi resmi TikTok"
        })

        rightScroll.addView(controls)

        workspace.addView(leftPanel,
            LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.MATCH_PARENT,
                2.2f
            ))

        workspace.addView(rightScroll,
            LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.MATCH_PARENT,
                1f
            ))

        root.addView(workspace)
        setContentView(root)
    }

    private fun makeText(
        value: String,
        size: Float
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(white)
            setPadding(5, 9, 5, 9)
        }
    }

    private fun makeButton(
        value: String,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            text = value
            textSize = 11f
            setTextColor(white)
            setBackgroundColor(blue)
            setOnClickListener { action() }

            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 3, 0, 3)
            }
        }
    }

    private fun pickVideo() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "video/*"
        }
        startActivityForResult(intent, REQUEST_VIDEO)
    }

    private fun pickImage() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "image/*"
        }
        startActivityForResult(intent, REQUEST_IMAGE)
    }

    @Deprecated("Legacy activity result")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_SCREEN) {
            statusText.text =
                if (resultCode == RESULT_OK && data != null) {
                    "● IZIN LAYAR DIBERIKAN"
                } else {
                    "● IZIN LAYAR DIBATALKAN"
                }
            return
        }

        if (resultCode != RESULT_OK || data?.data == null) {
            return
        }

        val uri: Uri = data.data!!

        when (requestCode) {
            REQUEST_VIDEO -> {
                imageView.visibility = View.GONE
                videoView.visibility = View.VISIBLE
                videoView.setVideoURI(uri)

                videoView.setOnPreparedListener {
                    it.isLooping = true
                    videoView.start()
                    statusText.text = "● VIDEO DIPUTAR BERULANG"
                }

                videoView.setOnErrorListener { _, _, _ ->
                    statusText.text = "● VIDEO TIDAK BISA DIPUTAR"
                    true
                }
            }

            REQUEST_IMAGE -> {
                videoView.stopPlayback()
                videoView.visibility = View.GONE
                imageView.visibility = View.VISIBLE
                imageView.setImageURI(uri)
                statusText.text = "● FOTO DITAMPILKAN"
            }
        }
    }
}
