package com.example.tamproject

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val idEditText = findViewById<EditText>(R.id.editTextId)
        val pwEditText = findViewById<EditText>(R.id.editTextPassword)
        val loginButton = findViewById<Button>(R.id.buttonLogin)
        val registerText = findViewById<TextView>(R.id.textRegister)
        val findAccountText = findViewById<TextView>(R.id.textFindAccount)

        loginButton.setOnClickListener {
            val inputId = idEditText.text.toString()
            val inputPw = pwEditText.text.toString()

            val sharedPref = getSharedPreferences("UserInfo", MODE_PRIVATE)
            val savedId = sharedPref.getString("userId", "")
            val savedPw = sharedPref.getString("userPw", "")

            if (inputId == savedId && inputPw == savedPw) {
                // 홈 화면으로 이동
                val intent = Intent(this, HomeActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "아이디 또는 비밀번호가 올바르지 않습니다.", Toast.LENGTH_SHORT).show()
            }
        }

        registerText.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }

        findAccountText.setOnClickListener {
            val intent = Intent(this, FindAccountActivity::class.java)
            startActivity(intent)
        }


    }
}