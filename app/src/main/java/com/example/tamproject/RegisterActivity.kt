package com.example.tamproject

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val editId = findViewById<EditText>(R.id.editRegisterId)
        val editPassword = findViewById<EditText>(R.id.editRegisterPassword)
        val editPasswordCheck = findViewById<EditText>(R.id.editRegisterPasswordCheck)
        val editName = findViewById<EditText>(R.id.editRegisterName)
        val editBirth = findViewById<EditText>(R.id.editRegisterBirth)
        val editEmail = findViewById<EditText>(R.id.editEmailId)
        val spinnerDomain = findViewById<Spinner>(R.id.spinnerEmail)
        val editDomain = findViewById<EditText>(R.id.editEmailDomain)
        val btnSubmit = findViewById<Button>(R.id.btnRegisterSubmit)


        spinnerDomain.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selected = parent.getItemAtPosition(position).toString()
                if (selected == "직접 입력") {
                    editDomain.visibility = View.VISIBLE
                } else {
                    editDomain.visibility = View.GONE
                    editDomain.setText("")
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        btnSubmit.setOnClickListener {
            val id = editId.text.toString()
            val pw = editPassword.text.toString()
            val pwCheck = editPasswordCheck.text.toString()
            val name = editName.text.toString()
            val birth = editBirth.text.toString()
            val email = editEmail.text.toString()

            val selectedDomain = spinnerDomain.selectedItem.toString()
            val domain = if (selectedDomain == "직접 입력") editDomain.text.toString().trim() else selectedDomain
            val fullEmail = "$email@$domain"


            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(fullEmail).matches()) {
                showToast("이메일 형식이 올바르지 않습니다.")
            }

            // 유효성 검사
            when {
                id.isEmpty() -> showToast("아이디를 입력하세요.")
                pw.length < 8 -> showToast("비밀번호는 8자 이상이어야 합니다.")
                pw != pwCheck -> showToast("비밀번호가 일치하지 않습니다.")
                name.isEmpty() -> showToast("이름을 입력하세요.")
                birth.isEmpty() -> showToast("생년월일을 입력하세요.")
                email.isEmpty() -> showToast("이메일을 입력하세요.")

                domain.isEmpty() -> showToast("도메인을 입력하거나 선택하세요.")
                !android.util.Patterns.EMAIL_ADDRESS.matcher(fullEmail).matches() ->
                    showToast("이메일 형식이 올바르지 않습니다.")

                else -> {
                    val sharedPref = getSharedPreferences("UserInfo", MODE_PRIVATE)
                    with(sharedPref.edit()) {
                        putString("userId", id)
                        putString("userPw", pw)
                        putString("userName", name)
                        putString("userBirth", birth)
                        putString("userEmail", fullEmail)
                        apply()
                    }
                    finish() // 현재 액티비티 종료
                }
            }
        }
    }

    private fun showToast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}
