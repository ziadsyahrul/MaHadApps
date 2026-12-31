package com.ziadsyahrul.mahadapps.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ziadsyahrul.mahadapps.R
import com.ziadsyahrul.mahadapps.activities.adapter.AdapterDzikir
import com.ziadsyahrul.mahadapps.activities.model.ModelDzikir

class DzikirPetangActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dzikir_petang)

        setSupportActionBar(findViewById<Toolbar>(R.id.toolbar_petang))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        findViewById<RecyclerView>(R.id.rvListDzikir).apply {
            layoutManager = LinearLayoutManager(this@DzikirPetangActivity)
            adapter = AdapterDzikir(ModelDzikir.load(assets, "dzikirpetang.json"))
        }
    }
}
