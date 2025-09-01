package com.example.tamproject

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class FindIdActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_find_id)

        val editName = findViewById<EditText>(R.id.editName)
        val editBirth = findViewById<EditText>(R.id.editBirth)
        val editEmail = findViewById<EditText>(R.id.editEmail)
        val btnFind = findViewById<Button>(R.id.btnFindIdSubmit)
        val btnBack = findViewById<Button>(R.id.btnBackToLogin)

        btnFind.setOnClickListener {
            val inputName = editName.text.toString().trim()
            val inputBirth = editBirth.text.toString().trim()
            val inputEmail = editEmail.text.toString().trim()

            if (inputName.isEmpty() || inputBirth.isEmpty() || inputEmail.isEmpty()) {
                showToast("모든 항목을 입력하세요.")
            } else {
                val sharedPref = getSharedPreferences("UserInfo", MODE_PRIVATE)
                val savedName = sharedPref.getString("userName", "")
                val savedBirth = sharedPref.getString("userBirth", "")
                val savedEmail = sharedPref.getString("userEmail", "")
                val savedId = sharedPref.getString("userId", "")

                if (inputName == savedName && inputBirth == savedBirth && inputEmail == savedEmail) {
                    showToast("아이디는 $savedId 입니다.")
                } else {
                    showToast("입력한 정보가 일치하지 않습니다.")
                }
            }
        }

        btnBack.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            startActivity(intent)
            finish()
        }
    }

    private fun showToast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}