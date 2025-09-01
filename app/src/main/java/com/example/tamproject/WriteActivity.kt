package com.example.tamproject

import android.content.Intent
import android.os.Bundle
import android.widget.RadioGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar

class WriteActivity : AppCompatActivity() {

    private lateinit var csdsId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_write)

        // 🔑 csdsId를 이전 페이지(InputActivity)에서 받아옴
        csdsId = intent.getStringExtra("csdsId") ?: "C01" // 또는 기본값

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "생성"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        toolbar.setNavigationOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
            finish()
        }


        val radioGroup = findViewById<RadioGroup>(R.id.radioGroupMain)

        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.radio1 -> {
                    val intent = Intent(this, AttackPathwayActivity::class.java)
                    intent.putExtra("csdsId", csdsId)
                    startActivity(intent)
                }
                R.id.radio2 -> {
                    val intent = Intent(this, ExploitSequenceActivity::class.java)
                    intent.putExtra("csdsId", csdsId)
                    startActivity(intent)
                }
                R.id.radio3 -> {
                    val intent = Intent(this, CmethodsActivity::class.java)
                    intent.putExtra("csdsId", csdsId)
                    startActivity(intent)
                }
                R.id.radio4 -> {
                    val intent = Intent(this, AllocateMethodsActivity::class.java)
                    intent.putExtra("csdsId", csdsId)
                    startActivity(intent)
                }
                R.id.radio5 -> {
                    val intent = Intent(this, MethodsActivity::class.java)
                    intent.putExtra("csdsId", csdsId)
                    startActivity(intent)
                }
            }
        }
    }
    override fun onResume() {
        super.onResume()
        val radioGroup = findViewById<RadioGroup>(R.id.radioGroupMain)
        radioGroup.clearCheck() // 라디오 선택 초기화
    }
}