package com.example.tamproject

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity



class InputActivity : AppCompatActivity() {

    private lateinit var editUserId: EditText
    private lateinit var btnAddUser: Button
    private lateinit var btnContinueUser: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        UserSession.userIdList = PreferenceHelper.loadUserList(this)
        setContentView(R.layout.activity_input)

        val toolbar: androidx.appcompat.widget.Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        editUserId = findViewById(R.id.editUserId)
        btnAddUser = findViewById(R.id.btnAddUser)
        btnContinueUser = findViewById(R.id.btnContinueUser)

        // 입력 시 계정 존재 여부에 따라 이어쓰기 버튼 표시
        editUserId.setOnFocusChangeListener { _, _ -> toggleContinueButton() }
        editUserId.setOnKeyListener { _, _, _ ->
            toggleContinueButton()
            false
        }

        btnAddUser.setOnClickListener {
            val input = editUserId.text.toString().trim()
            if (input.isEmpty()) {
                Toast.makeText(this, "계정 이름을 입력하세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (UserSession.userIdList.contains(input)) {
                Toast.makeText(this, "이미 존재하는 계정입니다. 이어쓰기를 이용하세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 새 계정 저장
            UserSession.userIdList.add(input)
            PreferenceHelper.saveUserList(this, UserSession.userIdList)

            // 초기값 설정
            val csdsId = input
            val totalCount = 5  // 기본 5개로 설정 (변경 가능)
            PreferenceHelper.setTotalCount(this, csdsId, totalCount)

            val intent = Intent(this, WriteActivity::class.java)
            intent.putExtra("csdsId", csdsId)
            intent.putExtra("totalCount", totalCount)
            intent.putExtra("continueIndex", 0)
            startActivity(intent)
        }

        btnContinueUser.setOnClickListener {
            val input = editUserId.text.toString().trim()
            if (!UserSession.userIdList.contains(input)) {
                Toast.makeText(this, "존재하지 않는 계정입니다.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val savedList = PreferenceHelper.loadPathwayList(this, input)
            val indexToContinue = savedList.size
            val totalCount = PreferenceHelper.getTotalCount(this, input) ?: 5


            val intent = Intent(this, WriteActivity::class.java)
            intent.putExtra("csdsId", input)
            intent.putExtra("totalCount", totalCount)
            intent.putExtra("continueIndex", indexToContinue)
            startActivity(intent)
        }
    }

    private fun toggleContinueButton() {
        val input = editUserId.text.toString().trim()
        btnContinueUser.visibility = if (UserSession.userIdList.contains(input)) View.VISIBLE else View.GONE
    }
}
