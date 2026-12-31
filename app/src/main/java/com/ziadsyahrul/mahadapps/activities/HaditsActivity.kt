package com.ziadsyahrul.mahadapps.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ziadsyahrul.mahadapps.R
import com.ziadsyahrul.mahadapps.activities.adapter.AdapterHadits
import com.ziadsyahrul.mahadapps.activities.model.ModelHadits
import com.ziadsyahrul.mahadapps.content.ContentCollection
import com.ziadsyahrul.mahadapps.content.ContentStore

class HaditsActivity : AppCompatActivity() {

    var adapterHadits: AdapterHadits? = null
    var modelHadits: MutableList<ModelHadits> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hadits)

        findViewById<Button>(R.id.btn_back_hadits).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

        findViewById<RecyclerView>(R.id.rvListHadits).setLayoutManager(LinearLayoutManager(this))
        findViewById<RecyclerView>(R.id.rvListHadits).setHasFixedSize(true)

        getHadits()

    }

    private fun getHadits() {
        modelHadits.addAll(ContentStore.get(this).load(ContentCollection.HADITS))
        adapterHadits = AdapterHadits(modelHadits)
        findViewById<RecyclerView>(R.id.rvListHadits).adapter = adapterHadits
    }
}