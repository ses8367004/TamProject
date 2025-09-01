package com.example.tamproject

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class FindPasswordActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_find_password)

        val editId = findViewById<EditText>(R.id.editPwFindId)
        val editName = findViewById<EditText>(R.id.editPwFindName)
        val editBirth = findViewById<EditText>(R.id.editPwFindBirth)
        val editEmail = findViewById<EditText>(R.id.editPwFindEmail)
        val btnFind = findViewById<Button>(R.id.btnFindPassword)
        val btnBack = findViewById<Button>(R.id.btnBackToLogin)

        btnFind.setOnClickListener {
            val inputId = editId.text.toString().trim()
            val inputName = editName.text.toString().trim()
            val inputBirth = editBirth.text.toString().trim()
            val inputEmail = editEmail.text.toString().trim()

            if (inputId.isEmpty() || inputName.isEmpty() || inputBirth.isEmpty() || inputEmail.isEmpty()) {
                Toast.makeText(this, "모든 정보를 입력해주세요.", Toast.LENGTH_SHORT).show()
            } else {
                val sharedPref = getSharedPreferences("UserInfo", MODE_PRIVATE)
                val savedId = sharedPref.getString("userId", "")
                val savedName = sharedPref.getString("userName", "")
                val savedBirth = sharedPref.getString("userBirth", "")
                val savedEmail = sharedPref.getString("userEmail", "")

                if (inputId == savedId && inputName == savedName && inputBirth == savedBirth && inputEmail == savedEmail) {
                    Toast.makeText(this, "비밀번호는: ${sharedPref.getString("userPw", "")}", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this, "입력하신 정보가 올바르지 않습니다.", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnBack.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}