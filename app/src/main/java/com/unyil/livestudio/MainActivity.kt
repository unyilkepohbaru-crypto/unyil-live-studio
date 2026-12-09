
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

        requestedOrientation =
            android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

        projectionManager =
            getSystemService(Context.MEDIA_PROJECTION_SERVICE)
                    as MediaProjectionManager

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(10, 5, 10, 5)
            setBackgroundColor(bg)
        }

        val header = TextView(this).apply {
            text = "UNYIL LIVE STUDIO"
            textSize = 22f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(56, 189, 248))
            setPadding(0, 8, 0, 8)
        }

        root.addView(header)

        // AREA PREVIEW VERTIKAL

        val previewArea = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
        }

        val portraitPreview = PortraitPreview(this)

        videoView = VideoView(this).apply {
            visibility = View.GONE
        }

        imageView = ImageView(this).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            visibility = View.GONE
        }

        portraitPreview.addView(videoView)
        portraitPreview.addView(imageView)

        previewArea.addView(
            portraitPreview,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        )

        root.addView(
            previewArea,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1.5f
            )
        )

        statusText = TextView(this).apply {
            text = "● VCAM SIAP DIGUNAKAN"
            textSize = 12f
            setTextColor(green)
            setPadding(5, 6, 5, 6)
        }

        root.addView(statusText)

        // KONTROL BAWAH

        val scroll = ScrollView(this).apply {
            setBackgroundColor(panel)
        }

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(10, 5, 10, 8)
        }

        controls.addView(makeText("SUMBER VCAM", 15f))

        controls.addView(makeButton("PILIH VIDEO GALERI") {
            pickVideo()
        })

        controls.addView(makeButton("PILIH FOTO GALERI") {
            pickImage()
        })

        controls.addView(makeText("KONTROL VIDEO", 15f))

        val videoButtons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        videoButtons.addView(
            makeButton("PUTAR") {
                if (videoView.visibility == View.VISIBLE) {
                    videoView.start()
                    statusText.text = "● VIDEO DIPUTAR"
                } else {
                    statusText.text = "● PILIH VIDEO DAHULU"
                }
            },
            LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )

        videoButtons.addView(
            makeButton("JEDA") {
                if (videoView.isPlaying) {
                    videoView.pause()
                    statusText.text = "● VIDEO DIJEDA"
                }
            },
            LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )

        controls.addView(videoButtons)

        controls.addView(makeButton("BERSIHKAN PREVIEW") {
            videoView.stopPlayback()
            videoView.visibility = View.GONE
            imageView.setImageURI(null)
            imageView.visibility = View.GONE
            statusText.text = "● PREVIEW KOSONG"
        })

        controls.addView(makeText("FITUR LIVE", 15f))

        controls.addView(makeButton("BAGIKAN LAYAR HP") {
            startActivityForResult(
                projectionManager.createScreenCaptureIntent(),
                REQUEST_SCREEN
            )
        })

        controls.addView(makeButton("PENGATURAN AUDIO") {
            statusText.text = "● AUDIO BELUM DIAKTIFKAN"
        })

        controls.addView(makeButton("MULAI LIVE") {
            statusText.text =
                "● MENUNGGU INTEGRASI SIARAN TIKTOK"
        })

        scroll.addView(controls)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1.1f
            )
        )

        setContentView(root)
    }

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

            val w = MeasureSpec.makeMeasureSpec(
                width, MeasureSpec.EXACTLY
            )
            val h = MeasureSpec.makeMeasureSpec(
                height, MeasureSpec.EXACTLY
            )

            for (i in 0 until childCount) {
                getChildAt(i).measure(w, h)
                getChildAt(i).layout(0, 0, width, height)
            }
        }

        override fun onLayout(
            changed: Boolean,
            left: Int,
            top: Int,
            right: Int,
            bottom: Int
        ) {
            for (i in 0 until childCount) {
                getChildAt(i).layout(
                    0, 0, measuredWidth, measuredHeight
                )
            }
        }
    }

    private fun makeText(value: String, size: Float): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(white)
            setPadding(5, 8, 5, 8)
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
                setMargins(3, 3, 3, 3)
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

        if (resultCode != RESULT_OK || data?.data == null) return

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
