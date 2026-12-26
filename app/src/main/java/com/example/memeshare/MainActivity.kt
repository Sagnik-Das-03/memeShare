package com.example.memeshare

import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.example.memeshare.MemeViewModel.Screen
import com.google.android.material.chip.ChipGroup

class MainActivity : AppCompatActivity() {
    private lateinit var model: MemeViewModel
    private val image by lazy { findViewById<ImageView>(R.id.image) }
    private val title by lazy { findViewById<TextView>(R.id.title) }
    private val details by lazy { findViewById<TextView>(R.id.details) }
    private val progress by lazy { findViewById<View>(R.id.progress) }
    private val failed by lazy { findViewById<View>(R.id.failed) }
    private val back by lazy { findViewById<View>(R.id.back) }
    private val share by lazy { findViewById<View>(R.id.share) }
    private var meme: Meme? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        model = ViewModelProvider(this).get(MemeViewModel::class.java)

        findViewById<ChipGroup>(R.id.subreddits).setOnCheckedStateChangeListener { group, ids ->
            ids.firstOrNull()?.let { model.choose(group.findViewById<View>(it).tag as String) }
        }
        findViewById<View>(R.id.next).setOnClickListener { model.next() }
        findViewById<View>(R.id.retry).setOnClickListener { model.retry() }
        back.setOnClickListener { model.back() }
        share.setOnClickListener { shareMeme() }
        model.screen.observe(this, ::render)
    }

    private fun render(screen: Screen) {
        meme = (screen as? Screen.Showing)?.meme
        progress.visibility = if (screen == Screen.Failed) View.GONE else View.VISIBLE
        failed.visibility = if (screen == Screen.Failed) View.VISIBLE else View.GONE
        share.isEnabled = meme != null
        back.isEnabled = (screen as? Screen.Showing)?.canGoBack == true
        title.text = meme?.title.orEmpty()
        details.text = meme?.let { getString(R.string.details, it.subreddit, it.ups) }.orEmpty()

        if (screen !is Screen.Showing) {
            Glide.with(this).clear(image)
            return
        }
        Glide.with(this).load(screen.meme.imageUrl)
            .transition(DrawableTransitionOptions.withCrossFade())
            .listener(pictureListener)
            .into(image)
        screen.next?.let { Glide.with(this).load(it.imageUrl).preload() }
    }

    private val pictureListener = object : RequestListener<Drawable> {
        override fun onLoadFailed(
            e: GlideException?, model: Any?, target: Target<Drawable>?, isFirstResource: Boolean
        ): Boolean {
            progress.visibility = View.GONE
            failed.visibility = View.VISIBLE
            return false
        }

        override fun onResourceReady(
            resource: Drawable?, model: Any?, target: Target<Drawable>?,
            dataSource: DataSource?, isFirstResource: Boolean
        ): Boolean {
            progress.visibility = View.GONE
            return false
        }
    }

    private fun shareMeme() {
        val meme = meme ?: return
        val text = getString(R.string.share_text, meme.title, meme.postUrl)
        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
        startActivity(Intent.createChooser(send, getString(R.string.share_title)))
    }
}
