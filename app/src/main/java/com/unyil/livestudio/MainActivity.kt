package com.unyil.livestudio

import android.app.Activity
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.view.Gravity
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        projectionManager =
            getSystemService(MEDIA_PROJECTION_SERVICE)
                as MediaProjectionManager

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 20, 18, 20)
            setBackgroundColor(Color.rgb(16, 24, 39))
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val title = TextView(this).apply {
            text = "UNYIL LIVE STUDIO"
            textSize = 27f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(56, 189, 248))
            setPadding(0, 10, 0, 5)
        }

        val subtitle = TextView(this).apply {
            text = "ANDROID LIVE CONTROL CENTER"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
        }

        val previewTitle = makeText("PREVIEW LIVE", 18f)

        val preview = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
        }

        videoView = VideoView(this)
        imageView = ImageView(this).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            visibility = android.view.View.GONE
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

        statusText = makeText("Status: Siap digunakan", 15f).apply {
            setTextColor(Color.rgb(74, 222, 128))
        }

        content.addView(title)
        content.addView(subtitle)
        content.addView(previewTitle)

        content.addView(preview,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                230
            ).apply {
                setMargins(0, 12, 0, 12)
            })

        content.addView(statusText)

        content.addView(makeText("MEDIA LIVE", 18f))
        content.addView(makeButton("PILIH VIDEO DARI GALERI") {
            pickVideo()
        })

        content.addView(makeButton("PILIH FOTO DARI GALERI") {
            pickImage()
        })

        content.addView(makeButton("PUTAR VIDEO") {
            videoView.start()
            statusText.text = "Video sedang diputar"
        })

        content.addView(makeButton("JEDA VIDEO") {
            videoView.pause()
            statusText.text = "Video dijeda"
        })

        content.addView(makeButton("BAGIKAN LAYAR HP") {
            val intent =
                projectionManager.createScreenCaptureIntent()
            startActivityForResult(intent, REQUEST_SCREEN)
        })

        content.addView(makeButton("MODE KAMERA") {
            statusText.text =
                "Mode kamera akan dikembangkan berikutnya"
        })

        content.addView(makeButton("PENGATURAN LIVE") {
            statusText.text =
                "Koneksi TikTok belum diaktifkan"
        })

        content.addView(makeButton("BERSIHKAN PREVIEW") {
            videoView.stopPlayback()
            videoView.visibility = android.view.View.GONE
            imageView.setImageURI(null)
            imageView.visibility = android.view.View.GONE
            statusText.text = "Preview dibersihkan"
        })

        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)
    }

    private fun makeText(value: String, size: Float): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(Color.WHITE)
            setPadding(0, 15, 0, 10)
        }
    }

    private fun makeButton(
        value: String,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            text = value
            setOnClickListener { action() }

            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 5, 0, 5)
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

        if (resultCode != RESULT_OK || data?.data == null) {
            return
        }

        val uri: Uri = data.data!!

        when (requestCode) {
            REQUEST_VIDEO -> {
                imageView.visibility = android.view.View.GONE
                videoView.visibility = android.view.View.VISIBLE
                videoView.setVideoURI(uri)
                videoView.setOnPreparedListener {
                    it.isLooping = true
                    videoView.start()
                    statusText.text = "Video sedang diputar berulang"
                }
            }

            REQUEST_IMAGE -> {
                videoView.stopPlayback()
                videoView.visibility = android.view.View.GONE
                imageView.visibility = android.view.View.VISIBLE
                imageView.setImageURI(uri)
                statusText.text = "Foto berhasil ditampilkan"
            }

            REQUEST_SCREEN -> {
                statusText.text =
                    "Izin berbagi layar berhasil diberikan"
            }
        }
    }
}

