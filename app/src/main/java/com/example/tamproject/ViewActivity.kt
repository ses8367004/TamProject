package com.example.tamproject

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.gson.Gson

class ViewActivity: AppCompatActivity() {
    private lateinit var csdsId: String
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view)

        val selected = intent.getStringExtra("selectedC") ?: ""
        val mode = intent.getStringExtra("mode") ?: "조회"
        csdsId = intent.getStringExtra("selectedC") ?: ""

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "$selected $mode"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            val intent = Intent(this, CsdsListActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
            finish()
        }

        val radioGroup = findViewById<RadioGroup>(R.id.radioGroupMain)

        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.radio1 -> {
                    val list = PreferenceHelper.loadPathwayList(this, csdsId)
                    if (list.isNotEmpty()) {
                        val intent = Intent(this, ViewAttackPathwayActivity::class.java)
                        intent.putExtra("csdsId", csdsId)
                        intent.putExtra("index", 0) // 첫 번째 항목부터 조회
                        intent.putExtra("isEdited", false) // 또는 true
                        startActivity(intent)
                    } else {
                        Toast.makeText(this, "저장된 Attack Pathway가 없습니다", Toast.LENGTH_SHORT).show()
                    }
                }
                R.id.radio2 -> {
                    val list = PreferenceHelper.loadExploitList(this, csdsId)
                    val intent = Intent(this, ViewExploitSequenceActivity::class.java)
                    intent.putExtra("exploit_list_json", Gson().toJson(list)) // ✅ 전체 리스트 넘김
                    intent.putExtra("index", 0) // 첫 페이지
                    startActivity(intent)
                }
                R.id.radio3 -> {
                    val intent = Intent(this,ViewCmethodsActivity::class.java)
                    intent.putExtra("csdsId", csdsId)
                    startActivity(intent)
                }
                R.id.radio4 -> {
                    val intent = Intent(this,ViewAllocatemethodsActivity::class.java)
                    intent.putExtra("csdsId", csdsId)
                    startActivity(intent)
                }
                R.id.radio5 -> {
                    val intent = Intent(this,ViewMethodsActivity::class.java)
                    intent.putExtra("csdsId", csdsId)
                    startActivity(intent)
                }
            }
        }

    }
}
