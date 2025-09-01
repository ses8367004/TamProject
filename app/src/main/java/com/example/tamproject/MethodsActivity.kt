package com.example.tamproject

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MethodsActivity : AppCompatActivity() {

    // ---------- 저장 모델 ----------
    data class SMethodRecord(
        val cmid: String,
        val methodType: String,                // 항상 "Shared"
        val cmidDescription: String,           // "S-xx-<controlMethod>" 또는 "S-xx"
        val controlMethod: String,
        val detailDesc: String,
        val responsibility: String,            // Spinner
        val blocked: String,                   // BL
        val allowed: String,                   // WL
        val implType: String,                  // Administrative/Operational/Technical
        val protect: String,                   // None/Low/Medium/High
        val detect: String,
        val respond: String,
        val cfg: String,                       // None/Low/Medium/High
        val info: String,
        val auth: String,                      // 0/1/2+
        val persistence: String,               // None/Low/Medium/High
        val triggerYes: Boolean,               // Trigger
        val reviewDate: String,                // 자유 입력
        val reviewFrequency: String,           // Semiannually/Biennial/When triggered/공란
        val reviewCurrent: String,             // "Not Review Triggered" | "Review Triggered"
        val initial: String,                   // Low/Medium/High/Conflict
        val om: String,                        // Low/Medium/High/Conflict
        val value: String,                     // 항상 공란 저장
        val burden: String,                    // 항상 공란 저장
        val effProtect: String,                // 항상 공란 저장
        val effDetect: String,                 // 항상 공란 저장
        val effRespond: String                 // 항상 공란 저장
    )

    // ---------- 뷰 참조 ----------
    private lateinit var tvCmid: TextView
    private lateinit var etMethodType: EditText
    private lateinit var etCmidDesc: EditText
    private lateinit var etControlMethod: EditText
    private lateinit var etDetailDesc: EditText

    private lateinit var spinnerResponsibility: Spinner
    private lateinit var etBlocked: EditText
    private lateinit var etAllowed: EditText

    private lateinit var spinnerImplType: Spinner
    private lateinit var spinnerProtect: Spinner
    private lateinit var spinnerDetect: Spinner
    private lateinit var spinnerRespond: Spinner

    private lateinit var spinnerConfig: Spinner
    private lateinit var spinnerInfo: Spinner
    private lateinit var spinnerAuth: Spinner
    private lateinit var spinnerPersistence: Spinner

    private lateinit var cbTrigger: CheckBox
    private lateinit var layoutReviewDate: LinearLayout
    private lateinit var etReviewDate: EditText
    private lateinit var tvReviewFrequency: TextView
    private lateinit var tvReviewCurrent: TextView

    private lateinit var spinnerInitial: Spinner
    private lateinit var spinnerOM: Spinner
    private lateinit var tvValue: TextView
    private lateinit var tvBurden: TextView

    private lateinit var tvEfficacyProtect: TextView
    private lateinit var tvEfficacyDetect: TextView
    private lateinit var tvEfficacyRespond: TextView

    private lateinit var btnAdd: Button
    private lateinit var btnSave: Button

    // ---------- 상태 ----------
    private lateinit var csdsId: String
    private val gson = Gson()
    private var nextSeq = 1

    // ---------- SharedPreferences ----------
    private fun prefs() = getSharedPreferences("SMethods_$csdsId", MODE_PRIVATE)

    private fun loadList(): MutableList<SMethodRecord> {
        val json = prefs().getString("list", "[]") ?: "[]"
        val type = object : TypeToken<MutableList<SMethodRecord>>() {}.type
        return gson.fromJson(json, type) ?: mutableListOf()
    }

    private fun saveList(list: List<SMethodRecord>) {
        prefs().edit().putString("list", gson.toJson(list)).apply()
    }

    // ---------- 시퀀스/CMID ----------
    // 2자리 고정이 아니라 어떤 자리수든 잡도록
    private fun parseSeq(cmid: String): Int? =
        Regex("""S-(\d+)""").find(cmid.trim())?.groupValues?.get(1)?.toIntOrNull()

    private fun computeNextSeq(list: List<SMethodRecord>): Int {
        val max = list.mapNotNull { parseSeq(it.cmid) }.maxOrNull() ?: 0
        return max + 1
    }

    private fun formatCmid(seq: Int) = "S-%02d".format(seq)

    private fun updateCmidDescription() {
        val cmid = tvCmid.text?.toString().orEmpty()
        val ctrl = etControlMethod.text?.toString().orEmpty().trim()
        etCmidDesc.setText(if (ctrl.isBlank()) cmid else "$cmid-$ctrl")
    }

    // ---------- 생명주기 ----------
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_methods) // 네 레이아웃 파일명

        csdsId = intent.getStringExtra("csdsId") ?: "C01"

        // Toolbar
        val toolbar: androidx.appcompat.widget.Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        bindViews()
        setUpSpinners()

        etMethodType.setText("Shared") // 고정
        tvReviewCurrent.text = "Not Review Triggered"
        tvReviewFrequency.text = ""

        // 저장 목록 기준으로 다음 번호 결정
        val saved = loadList()
        nextSeq = computeNextSeq(saved)
        tvCmid.text = formatCmid(nextSeq)
        updateCmidDescription()

        // Control Method 변경 -> CMID-Description 자동 반영
        etControlMethod.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = updateCmidDescription()
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Trigger 체크/해제
        cbTrigger.setOnCheckedChangeListener { _, isChecked ->
            layoutReviewDate.visibility = if (isChecked) View.VISIBLE else View.GONE
            if (!isChecked) etReviewDate.setText("")
            updateReviewCurrent()
        }
        etReviewDate.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = updateReviewCurrent()
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Persistence -> Review Frequency 연동
        spinnerPersistence.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                tvReviewFrequency.text = mapReviewFrequency(selected(spinnerPersistence))
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // ✅ [추가]: 폼만 초기화. CMID는 "올리지 않음"
        btnAdd.setOnClickListener {
            clearFormExceptIds()
            // 번호 유지
            updateCmidDescription()
            Toast.makeText(this, "초기화되었습니다. 저장하면 ${tvCmid.text} 로 저장됩니다.", Toast.LENGTH_SHORT).show()
        }

        // ✅ [저장]: 저장 + HomeActivity로 복귀
        btnSave.setOnClickListener {
            // 안전망: 리스트가 비어 있는데 현재 CMID가 S-01이 아니면 강제로 S-01로 저장
            val currentList = loadList()
            if (currentList.isEmpty()) {
                val want = "S-01"
                if (tvCmid.text?.toString() != want) {
                    tvCmid.text = want
                    updateCmidDescription()
                }
            }

            val rec = collectRecord() ?: return@setOnClickListener
            val list = currentList.toMutableList()
            list.add(rec)
            saveList(list)

            // 홈으로 이동
            startActivity(Intent(this, HomeActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            })
            finish()
        }
    }

    // ---------- 바인딩 ----------
    private fun bindViews() {
        tvCmid = findViewById(R.id.tvCmid)
        etMethodType = findViewById(R.id.etMethodType)
        etCmidDesc = findViewById(R.id.etCmidDesc)
        etControlMethod = findViewById(R.id.etControlMethod)
        etDetailDesc = findViewById(R.id.etDetailDesc)

        spinnerResponsibility = findViewById(R.id.spinnerResponsibility)
        etBlocked = findViewById(R.id.etBlocked)
        etAllowed = findViewById(R.id.etAllowed)

        spinnerImplType = findViewById(R.id.spinnerImplType)
        spinnerProtect = findViewById(R.id.spinnerProtect)
        spinnerDetect = findViewById(R.id.spinnerDetect)
        spinnerRespond = findViewById(R.id.spinnerRespond)

        spinnerConfig = findViewById(R.id.spinnerConfig)
        spinnerInfo = findViewById(R.id.spinnerInfo)
        spinnerAuth = findViewById(R.id.spinnerAuth)
        spinnerPersistence = findViewById(R.id.spinnerPersistence)

        cbTrigger = findViewById(R.id.cbTrigger)
        layoutReviewDate = findViewById(R.id.layoutReviewDate)
        etReviewDate = findViewById(R.id.etReviewDate)
        tvReviewFrequency = findViewById(R.id.tvReviewFrequency)
        tvReviewCurrent = findViewById(R.id.tvReviewCurrent)

        spinnerInitial = findViewById(R.id.spinnerInitial)
        spinnerOM = findViewById(R.id.spinnerOM)
        tvValue = findViewById(R.id.tvValue)
        tvBurden = findViewById(R.id.tvBurden)

        tvEfficacyProtect = findViewById(R.id.tvEfficacyProtect)
        tvEfficacyDetect = findViewById(R.id.tvEfficacyDetect)
        tvEfficacyRespond = findViewById(R.id.tvEfficacyRespond)

        btnAdd = findViewById(R.id.btnAdd)
        btnSave = findViewById(R.id.btnSave)
    }

    // ---------- 스피너 세팅 ----------
    private fun setUpSpinners() {
        fun attach(sp: Spinner, items: List<String>) {
            sp.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, items)
            sp.setSelection(0, false)
        }

        attach(spinnerResponsibility, listOf("선택", "Buyer", "Supplier", "Shared"))
        attach(spinnerImplType, listOf("선택", "Administrative", "Operational", "Technical"))

        val levels = listOf("선택", "None", "Low", "Medium", "High")
        attach(spinnerProtect, levels)
        attach(spinnerDetect, levels)
        attach(spinnerRespond, levels)
        attach(spinnerConfig, levels)
        attach(spinnerInfo, levels)
        attach(spinnerPersistence, levels)

        attach(spinnerAuth, listOf("선택", "0", "1", "2+"))
        attach(spinnerInitial, listOf("선택", "Low", "Medium", "High", "Conflict"))
        attach(spinnerOM, listOf("선택", "Low", "Medium", "High", "Conflict"))
    }

    // ---------- 로직 ----------
    private fun selected(sp: Spinner) = sp.selectedItem?.toString()?.trim().orEmpty()

    private fun mapReviewFrequency(persistence: String): String = when (persistence) {
        "Low" -> "Semiannually"
        "Medium" -> "Biennial"
        "High" -> "When triggered"
        else -> ""
    }

    private fun updateReviewCurrent() {
        val triggered = cbTrigger.isChecked && etReviewDate.text?.toString()?.isNotBlank() == true
        tvReviewCurrent.text = if (triggered) "Review Triggered" else "Not Review Triggered"
    }

    private fun clearFormExceptIds() {
        // 고정/자동
        etMethodType.setText("Shared")

        // 사용자 입력/선택 초기화
        etControlMethod.setText("")
        etDetailDesc.setText("")
        setSpinner(spinnerResponsibility, 0)

        etBlocked.setText("")
        etAllowed.setText("")

        setSpinner(spinnerImplType, 0)
        setSpinner(spinnerProtect, 0)
        setSpinner(spinnerDetect, 0)
        setSpinner(spinnerRespond, 0)

        setSpinner(spinnerConfig, 0)
        setSpinner(spinnerInfo, 0)
        setSpinner(spinnerAuth, 0)
        setSpinner(spinnerPersistence, 0)

        cbTrigger.isChecked = false
        layoutReviewDate.visibility = View.GONE
        etReviewDate.setText("")
        tvReviewFrequency.text = ""
        tvReviewCurrent.text = "Not Review Triggered"

        setSpinner(spinnerInitial, 0)
        setSpinner(spinnerOM, 0)

        // 항상 공란 유지
        tvValue.text = ""
        tvBurden.text = ""
        tvEfficacyProtect.text = ""
        tvEfficacyDetect.text = ""
        tvEfficacyRespond.text = ""
    }

    private fun setSpinner(sp: Spinner, index: Int) = sp.setSelection(index, false)

    private fun collectRecord(): SMethodRecord? {
        val cmid = tvCmid.text?.toString().orEmpty()
        if (cmid.isBlank()) {
            Toast.makeText(this, "CMID가 비었습니다.", Toast.LENGTH_SHORT).show()
            return null
        }
        return SMethodRecord(
            cmid = cmid,
            methodType = "Shared",
            cmidDescription = etCmidDesc.text?.toString().orEmpty(),
            controlMethod = etControlMethod.text?.toString().orEmpty(),
            detailDesc = etDetailDesc.text?.toString().orEmpty(),
            responsibility = selected(spinnerResponsibility),
            blocked = etBlocked.text?.toString().orEmpty(),
            allowed = etAllowed.text?.toString().orEmpty(),
            implType = selected(spinnerImplType),
            protect = selected(spinnerProtect),
            detect = selected(spinnerDetect),
            respond = selected(spinnerRespond),
            cfg = selected(spinnerConfig),
            info = selected(spinnerInfo),
            auth = selected(spinnerAuth),
            persistence = selected(spinnerPersistence),
            triggerYes = cbTrigger.isChecked,
            reviewDate = etReviewDate.text?.toString().orEmpty(),
            reviewFrequency = tvReviewFrequency.text?.toString().orEmpty(),
            reviewCurrent = tvReviewCurrent.text?.toString().orEmpty().ifBlank { "Not Review Triggered" },
            initial = selected(spinnerInitial),
            om = selected(spinnerOM),
            value = "",          // 항상 공란 저장
            burden = "",         // 항상 공란 저장
            effProtect = "",     // 항상 공란 저장
            effDetect = "",      // 항상 공란 저장
            effRespond = ""      // 항상 공란 저장
        )
    }
}
