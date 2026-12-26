package com.example.memeshare

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.android.volley.DefaultRetryPolicy
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONException

private const val BATCH = 20

/** Keeps the memes seen so far, so Back works and turning the phone loses nothing. */
class MemeViewModel(app: Application) : AndroidViewModel(app) {
    sealed class Screen {
        object Loading : Screen()
        object Failed : Screen()
        data class Showing(val meme: Meme, val next: Meme?, val canGoBack: Boolean) : Screen()
    }

    val screen = MutableLiveData<Screen>(Screen.Loading)
    var subreddit = "programmingmemes"
        private set

    private val queue = Volley.newRequestQueue(app)
    private val memes = mutableListOf<Meme>()
    private var position = 0

    init {
        load()
    }

    fun choose(name: String) {
        if (name == subreddit) return
        subreddit = name
        queue.cancelAll(this)
        memes.clear()
        position = 0
        load()
    }

    fun next() {
        if (screen.value == Screen.Loading) return
        position++
        show()
    }

    fun back() {
        if (position == 0) return
        position--
        show()
    }

    fun retry() = show()

    private fun show() {
        val meme = memes.getOrNull(position) ?: return load()
        screen.value = Screen.Showing(meme, memes.getOrNull(position + 1), position > 0)
    }

    private fun load() {
        screen.value = Screen.Loading
        val request = JsonObjectRequest(
            Request.Method.GET, "https://meme-api.com/gimme/$subreddit/$BATCH", null,
            { reply ->
                val fresh = try {
                    parseMemes(reply).filter { new -> memes.none { it.postUrl == new.postUrl } }
                } catch (e: JSONException) {
                    emptyList()
                }
                memes += fresh
                if (fresh.isEmpty()) screen.value = Screen.Failed else show()
            },
            { screen.value = Screen.Failed }
        )
        request.tag = this
        request.retryPolicy = DefaultRetryPolicy(10_000, 1, 1f)
        queue.add(request)
    }

    override fun onCleared() = queue.stop()
}
