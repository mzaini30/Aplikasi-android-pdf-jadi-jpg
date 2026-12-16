package com.mzaini30.pdfkejpg

import android.app.*
import android.os.*
import android.content.*
import android.graphics.*
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.view.*
import android.widget.*
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import java.io.*
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val picker = 42
    private val bannerId = "ca-app-pub-5171594202853468/9643478611"
    private val interstitialId = "ca-app-pub-5171594202853468/6612147288"
    private var interstitial: InterstitialAd? = null
    private var lastAdShown = 0L

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 60, 40, 40) }
        val title = TextView(this).apply { text = "Konversi PDF ke JPG"; textSize = 25f; setTextColor(Color.BLACK) }
        val button = Button(this).apply {
            text = "Pilih PDF"
            setOnClickListener { startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply { type = "application/pdf"; addCategory(Intent.CATEGORY_OPENABLE) }, picker) }
        }
        status = TextView(this).apply { text = "Pilih file PDF untuk mulai.\nHasil JPG disimpan di folder Download/PdfToJpg."; textSize = 16f; setPadding(0, 30, 0, 0) }
        layout.addView(title); layout.addView(button); layout.addView(status)
        layout.addView(AdView(this).apply {
            setAdSize(AdSize.BANNER); setAdUnitId(bannerId)
            MobileAds.initialize(this@MainActivity) {}
            loadAd(AdRequest.Builder().build())
        })
        setContentView(layout)
        loadInterstitial()
    }

    private fun loadInterstitial() {
        InterstitialAd.load(this, interstitialId, AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(ad: InterstitialAd) {
                interstitial = ad
                ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                    override fun onAdDismissedFullScreenContent() { interstitial = null; loadInterstitial() }
                    override fun onAdFailedToShowFullScreenContent(e: AdError) { interstitial = null; loadInterstitial() }
                    override fun onAdShowedFullScreenContent() {}
                }
            }
            override fun onAdFailedToLoad(e: LoadAdError) { interstitial = null }
        })
    }

    override fun onActivityResult(r: Int, c: Int, d: Intent?) {
        super.onActivityResult(r, c, d)
        if (r == picker && c == RESULT_OK) d?.data?.let { convert(it) }
    }

    private fun convert(uri: Uri) {
        status.text = "Sedang mengolah…"
        Executors.newSingleThreadExecutor().execute {
            try {
                contentResolver.openFileDescriptor(uri, "r")!!.use { pfd ->
                    PdfRenderer(pfd).use { pdf ->
                        val base = getName(uri).substringBeforeLast('.', getName(uri))
                        val digits = if (pdf.pageCount >= 10) 2 else 1
                        for (i in 0 until pdf.pageCount) {
                            pdf.openPage(i).use { page ->
                                val w = page.width * 2; val h = page.height * 2
                                val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                                bmp.eraseColor(Color.WHITE)
                                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                                saveJpeg(bmp, "${base}_${String.format("%0${digits}d", i + 1)}.jpg")
                                bmp.recycle()
                            }
                        }
                        runOnUiThread {
                            status.text = "Selesai: ${pdf.pageCount} JPG tersimpan di Download/PdfToJpg (bisa dilihat di file manager)."
                            val now = System.currentTimeMillis()
                            val ad = interstitial
                            if (ad != null && now - lastAdShown >= 30_000L) { lastAdShown = now; ad.show(this) }
                        }
                    }
                }
            } catch (e: Exception) {
                runOnUiThread { status.text = "Gagal: ${e.message}" }
            }
        }
    }

    private fun saveJpeg(bmp: Bitmap, name: String) {
        val v = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
            put(MediaStore.MediaColumns.RELATIVE_PATH, "Download/PdfToJpg")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val item = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v)!!
        contentResolver.openOutputStream(item)!!.use { bmp.compress(Bitmap.CompressFormat.JPEG, 95, it) }
        v.clear(); v.put(MediaStore.MediaColumns.IS_PENDING, 0)
        contentResolver.update(item, v, null, null)
    }

    private fun getName(u: Uri): String {
        var n = "dokumen.pdf"
        contentResolver.query(u, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) n = it.getString(0)
        }
        return n
    }
}
