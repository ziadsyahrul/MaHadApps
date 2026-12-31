package com.ziadsyahrul.mahadapps.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ziadsyahrul.mahadapps.R
import com.ziadsyahrul.mahadapps.activities.adapter.ArticleAdapter
import com.ziadsyahrul.mahadapps.content.ContentCollection
import com.ziadsyahrul.mahadapps.content.ContentStore

class ArticleActivity : AppCompatActivity() {

    companion object {
        val INTENT_PARCELABLE = "OBJECT_INTENT"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_article)

        val articles = ContentStore.get(this).load(ContentCollection.ARTICLES)

        val recyclerView = findViewById<RecyclerView>(R.id.article_recycler)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.setHasFixedSize(true)
        recyclerView.adapter = ArticleAdapter(this, articles){
            val intent = Intent(this, DetailArticleActivity::class.java)
            intent.putExtra(INTENT_PARCELABLE, it)
            startActivity(intent)
        }

    }
}