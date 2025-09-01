package com.example.tamproject

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class HomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val btnLook = findViewById<Button>(R.id.btnLook)
        val btnCreate = findViewById<Button>(R.id.btnCreate)
        val btnEdit = findViewById<Button>(R.id.btnEdit)
        val btnDelete = findViewById<Button>(R.id.btnDelete)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        btnLook.setOnClickListener {
            val intent = Intent(this, CsdsListActivity::class.java)
            intent.putExtra("mode", "조회")
            startActivity(intent)
        }

        btnCreate.setOnClickListener {
            val intent = Intent(this, InputActivity::class.java)
            startActivity(intent)
        }

        btnEdit.setOnClickListener {
            val intent = Intent(this, EditHomeActivity::class.java)
            intent.putExtra("mode", "수정")
            startActivity(intent)
        }

        btnDelete.setOnClickListener {
            val intent = Intent(this, DeleteHomeActivity::class.java)
            intent.putExtra("mode", "삭제")
            startActivity(intent)
        }

        btnLogout.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }
}
