package com.ziadsyahrul.mahadapps.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import com.denzcoskun.imageslider.ImageSlider
import com.denzcoskun.imageslider.constants.ScaleTypes
import com.denzcoskun.imageslider.interfaces.ItemClickListener
import com.denzcoskun.imageslider.models.SlideModel
import com.ziadsyahrul.mahadapps.R
import com.ziadsyahrul.mahadapps.content.ContentCollection
import com.ziadsyahrul.mahadapps.content.ContentStore

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setUpSlider()

        // doa harian
        val img_doa = findViewById<ImageView>(R.id.img_doa_harian)
        img_doa.setOnClickListener {
            val intent = Intent(this, DoaHarianActivity::class.java)
            startActivity(intent)
        }


        val img_dzikir_pagi = findViewById<ImageView>(R.id.img_dzikir_pagi)
        img_dzikir_pagi.setOnClickListener {
            val intent = Intent(this, DzikirPagiActivity::class.java)
            startActivity(intent)
        }

        val img_dzikir_petang = findViewById<ImageView>(R.id.img_dzikir_petang)
        img_dzikir_petang.setOnClickListener {
            val intent = Intent(this, DzikirPetangActivity::class.java)
            startActivity(intent)
        }

        val img_hadits = findViewById<ImageView>(R.id.img_dalil)
        img_hadits.setOnClickListener {
            val intent = Intent(this, HaditsActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setUpSlider() {
        val store = ContentStore.get(this)
        val banners = store.load(ContentCollection.BANNERS)
        val slides = if (banners.isEmpty()) {
            listOf(R.drawable.fix1, R.drawable.fix2, R.drawable.fix3, R.drawable.fix4)
                .map { SlideModel(it, ScaleTypes.FIT) }
        } else {
            banners.map { SlideModel(store.imageUri(it.imageUrl), ScaleTypes.FIT) }
        }

        val imageSlider = findViewById<ImageSlider>(R.id.image_slider)
        imageSlider.setImageList(slides)
        imageSlider.setItemClickListener(object : ItemClickListener {
            override fun onItemSelected(position: Int) {
                val articleId = banners.getOrNull(position)?.articleId
                val article = articleId?.let { id ->
                    store.load(ContentCollection.ARTICLES).find { it.id == id }
                }
                val intent = if (article == null) {
                    Intent(this@MainActivity, ArticleActivity::class.java)
                } else {
                    Intent(this@MainActivity, DetailArticleActivity::class.java)
                        .putExtra(ArticleActivity.INTENT_PARCELABLE, article)
                }
                startActivity(intent)
            }
        })
    }
}
