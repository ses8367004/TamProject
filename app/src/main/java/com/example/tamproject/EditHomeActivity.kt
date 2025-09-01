package com.example.tamproject

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class EditHomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_home)

        UserSession.userIdList = PreferenceHelper.loadUserList(this)

        val mode = intent.getStringExtra("mode") ?: "수정"

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = mode
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
            finish()
        }

        val recycler = findViewById<RecyclerView>(R.id.recyclerUserList)
        recycler.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = false
            reverseLayout = false
        }

        val adapter = UserListAdapter(UserSession.userIdList) { selectedId, position->
            val intent = Intent(this,EditActivity::class.java)
            intent.putExtra("csdsId", selectedId)
            startActivity(intent)
        }

        recycler.adapter = adapter

    }
}