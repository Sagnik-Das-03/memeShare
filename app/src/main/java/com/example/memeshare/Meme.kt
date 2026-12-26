package com.example.memeshare

import org.json.JSONObject

data class Meme(val title: String, val imageUrl: String, val postUrl: String, val subreddit: String, val ups: Int)

/** Reads the reply from meme-api.com, leaving out adult posts and spoilers. */
fun parseMemes(reply: JSONObject): List<Meme> {
    val memes = reply.getJSONArray("memes")
    return (0 until memes.length()).map { memes.getJSONObject(it) }
        .filterNot { it.optBoolean("nsfw") || it.optBoolean("spoiler") }
        .map {
            Meme(
                it.getString("title"),
                it.getString("url"),
                it.getString("postLink"),
                it.getString("subreddit"),
                it.optInt("ups")
            )
        }
}
