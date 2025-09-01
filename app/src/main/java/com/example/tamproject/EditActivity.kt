package com.example.tamproject

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.Toolbar
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson

class EditActivity : AppCompatActivity() {

    private lateinit var csdsId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit)

        csdsId = intent.getStringExtra("csdsId") ?: "C01"

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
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
                    val list = PreferenceHelper.loadPathwayList(this, csdsId)
                    if (list.isNotEmpty()) {
                        val intent = Intent(this, EditAttackPathwayActivity::class.java)
                        intent.putExtra("csdsId", csdsId)
                        intent.putExtra("index", 0)  // 첫 번째부터
                        intent.putExtra("totalCount", list.size)  // 🔥 이거 추가해야함
                        startActivity(intent)
                    }
                }
                R.id.radio2 -> {
                    val exploitList = PreferenceHelper.loadExploitList(this, csdsId) // ✅ 이 줄 추가
                    val gson = Gson()
                    val exploitJson = gson.toJson(exploitList)

                    val intent = Intent(this, EditExploitsequenceActivity::class.java)
                    intent.putExtra("exploit_json", exploitJson)
                    intent.putExtra("csdsId", csdsId)
                    startActivity(intent)
                }
                R.id.radio3 -> {
                    val intent = Intent(this, EditCmethodsActivity::class.java)
                    intent.putExtra("csdsId", csdsId)
                    startActivity(intent)
                }
                R.id.radio4 -> {
                    val intent = Intent(this, EditAllocatemethodsActivity::class.java)
                    intent.putExtra("csdsId", csdsId)
                    startActivity(intent)
                }
                R.id.radio5 -> {
                    val intent = Intent(this, EditMethodsActivity::class.java)
                    intent.putExtra("csdsId", csdsId)
                    startActivity(intent)
                }
            }
        }
    }
}