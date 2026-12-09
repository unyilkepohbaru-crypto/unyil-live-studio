package com.unyil.livestudio

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*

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
            getSystemService(Context.MEDIA_PROJECTION_SERVICE)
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
            setPadding(0, 5, 0, 5)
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

        // PANEL PREVIEW

        val leftPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(5, 5, 8, 5)
            setBackgroundColor(panel)
        }

        leftPanel.addView(makeText("PREVIEW VCAM 9:16", 16f))

        val previewArea = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
        }

        val portraitCanvas = PortraitPreview(this).apply {
            setBackgroundColor(Color.BLACK)
        }

        videoView = VideoView(this).apply {
            visibility = View.GONE
        }

        imageView = ImageView(this).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            visibility = View.GONE
        }

        portraitCanvas.addView(
            videoView,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        portraitCanvas.addView(
            imageView,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        previewArea.addView(
            portraitCanvas,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        )

        leftPanel.addView(
            previewArea,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        statusText = makeText("● VCAM SIAP DIGUNAKAN", 13f).apply {
            setTextColor(green)
        }

        leftPanel.addView(statusText)

        // PANEL KONTROL

        val rightScroll = ScrollView(this).apply {
            setBackgroundColor(panel)
        }

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(10, 5, 10, 5)
        }

        controls.addView(makeText("SUMBER VCAM", 15f))

        controls.addView(makeButton("PILIH VIDEO GALERI") {
            pickVideo()
        })

        controls.addView(makeButton("PILIH FOTO GALERI") {
            pickImage()
        })

        controls.addView(makeText("KONTROL VIDEO", 15f))

        controls.addView(makeButton("PUTAR VIDEO") {
            if (videoView.visibility == View.VISIBLE) {
                videoView.start()
                statusText.text = "● VIDEO DIPUTAR"
            } else {
                statusText.text = "● PILIH VIDEO TERLEBIH DAHULU"
            }
        })

        controls.addView(makeButton("JEDA VIDEO") {
            if (videoView.isPlaying) {
                videoView.pause()
                statusText.text = "● VIDEO DIJEDA"
            }
        })

        controls.addView(makeButton("BERSIHKAN PREVIEW") {
            videoView.stopPlayback()
            videoView.visibility = View.GONE
            imageView.setImageURI(null)
            imageView.visibility = View.GONE
            statusText.text = "● PREVIEW KOSONG"
        })

        controls.addView(makeText("BERBAGI LAYAR", 15f))

        controls.addView(makeButton("BAGIKAN LAYAR HP") {
            val intent =
                projectionManager.createScreenCaptureIntent()
            startActivityForResult(intent, REQUEST_SCREEN)
        })

        controls.addView(makeText("PENGATURAN", 15f))

        controls.addView(makeButton("PENGATURAN AUDIO") {
            statusText.text = "● PENGATURAN AUDIO BELUM AKTIF"
        })

        controls.addView(makeButton("KAMERA HP") {
            statusText.text = "● KAMERA HP BELUM DIAKTIFKAN"
        })

        controls.addView(makeButton("KAMERA USB") {
            statusText.text = "● KAMERA USB BELUM DIAKTIFKAN"
        })

        controls.addView(makeButton("MULAI LIVE") {
            statusText.text =
                "● MENUNGGU INTEGRASI SIARAN TIKTOK"
        })

        rightScroll.addView(controls)

        workspace.addView(
            leftPanel,
            LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.MATCH_PARENT,
                2.2f
            )
        )

        workspace.addView(
            rightScroll,
            LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.MATCH_PARENT,
                1f
            )
        )

        root.addView(workspace)
        setContentView(root)
    }

    // PREVIEW VERTIKAL 9:16

    private class PortraitPreview(context: Context) :
        FrameLayout(context) {

        override fun onMeasure(
            widthMeasureSpec: Int,
            heightMeasureSpec: Int
        ) {
            val maxWidth = MeasureSpec.getSize(widthMeasureSpec)
            val maxHeight = MeasureSpec.getSize(heightMeasureSpec)

            val width = minOf(
                maxWidth,
                (maxHeight * 9f / 16f).toInt()
            )

            val height = (width * 16f / 9f).toInt()

            setMeasuredDimension(width, height)

            val childWidth = MeasureSpec.makeMeasureSpec(
                width,
                MeasureSpec.EXACTLY
            )

            val childHeight = MeasureSpec.makeMeasureSpec(
                height,
                MeasureSpec.EXACTLY
            )

            for (i in 0 until childCount) {
                getChildAt(i).measure(childWidth, childHeight)
            }
        }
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
                    "● IZIN BERBAGI LAYAR DIBERIKAN"
                } else {
                    "● BERBAGI LAYAR DIBATALKAN"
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
                    statusText.text = "● VIDEO VCAM BERULANG"
                }

                videoView.setOnErrorListener { _, _, _ ->
                    statusText.text = "● VIDEO GAGAL DIPUTAR"
                    true
                }
            }

            REQUEST_IMAGE -> {
                videoView.stopPlayback()
                videoView.visibility = View.GONE
                imageView.visibility = View.VISIBLE
                imageView.setImageURI(uri)
                statusText.text = "● FOTO VCAM DITAMPILKAN"
            }
        }
    }
}
