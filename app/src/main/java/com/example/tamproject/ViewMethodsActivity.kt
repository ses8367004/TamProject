package com.example.tamproject

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ViewMethodsActivity : AppCompatActivity() {

    // 생성/수정과 동일한 저장 포맷
    data class SMethodRecord(
        val cmid: String,
        val methodType: String,                // 항상 "Shared"
        val cmidDescription: String,           // "S-xx-<controlMethod>" or "S-xx"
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
        val value: String,                     // 저장값(읽기전용)
        val burden: String,                    // 저장값(읽기전용)
        val effProtect: String,                // 저장값(읽기전용)
        val effDetect: String,                 // 저장값(읽기전용)
        val effRespond: String                 // 저장값(읽기전용)
    )

    // 뷰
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

    private lateinit var btnPrev: Button
    private lateinit var btnNext: Button
    private lateinit var btnComplete: Button

    // 상태
    private lateinit var csdsId: String
    private val gson = Gson()
    private var list: MutableList<SMethodRecord> = mutableListOf()
    private var index = 0

    // 저장소
    private fun prefs() = getSharedPreferences("SMethods_$csdsId", MODE_PRIVATE)

    private fun loadList(): MutableList<SMethodRecord> {
        val json = prefs().getString("list", "[]") ?: "[]"
        val type = object : TypeToken<MutableList<SMethodRecord>>() {}.type
        return gson.fromJson(json, type) ?: mutableListOf()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 레이아웃 파일명: activity_view_methods.xml
        setContentView(R.layout.activity_view_methods)

        csdsId = intent.getStringExtra("csdsId") ?: "C01"
        index = intent.getIntExtra("index", 0).coerceAtLeast(0)

        // Toolbar
        val toolbar: androidx.appcompat.widget.Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        bindViews()
        setUpSpinners()
        disableAllInputs() // ✅ 읽기 전용

        // 데이터 로드
        list = loadList().map { it.copy(cmid = it.cmid.trim()) }.toMutableList()
        sortByCmidNumber(list)

        if (list.isEmpty()) {
            Toast.makeText(this, "저장된 S Methods가 없습니다.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        if (index !in list.indices) index = 0

        fillForm(list[index])
        updateNavButtons()

        // 네비 버튼
        btnPrev.setOnClickListener {
            index--
            fillForm(list[index])
            updateNavButtons()
            scrollToTop()
        }
        btnNext.setOnClickListener {
            index++
            fillForm(list[index])
            updateNavButtons()
            scrollToTop()
        }
        btnComplete.setOnClickListener {
            // 홈으로 복귀
            startActivity(Intent(this, HomeActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            })
            finish()
        }
    }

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

        tvEfficacyProtect = findViewById(R.id.tvEffectivenessProtect)
        tvEfficacyDetect = findViewById(R.id.tvEffectivenessDetect)
        tvEfficacyRespond = findViewById(R.id.tvEffectivenessRespond)

        btnPrev = findViewById(R.id.btnPrev)
        btnNext = findViewById(R.id.btnNext)
        btnComplete = findViewById(R.id.btnComplete)

        // 고정값
        etMethodType.setText("Shared")
    }

    private fun setUpSpinners() {
        fun attach(sp: Spinner, items: List<String>) {
            sp.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, items)
        }
        // 공란(맨 앞) 옵션 포함 — 저장된 값이 공란일 수 있으므로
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

    private fun disableAllInputs() {
        // EditText/Spinner/CheckBox 전부 비활성화 (읽기 전용)
        arrayOf(
            etMethodType, etCmidDesc, etControlMethod, etDetailDesc,
            etBlocked, etAllowed, etReviewDate
        ).forEach { it.isEnabled = false }

        arrayOf(
            spinnerResponsibility, spinnerImplType, spinnerProtect, spinnerDetect, spinnerRespond,
            spinnerConfig, spinnerInfo, spinnerAuth, spinnerPersistence,
            spinnerInitial, spinnerOM
        ).forEach {
            it.isEnabled = false
            it.isClickable = false
        }

        cbTrigger.isEnabled = false
    }

    private fun fillForm(rec: SMethodRecord) {
        tvCmid.text = rec.cmid
        etMethodType.setText("Shared")
        etCmidDesc.setText(rec.cmidDescription)
        etControlMethod.setText(rec.controlMethod)
        etDetailDesc.setText(rec.detailDesc)

        setSpinnerByValue(spinnerResponsibility, rec.responsibility)
        etBlocked.setText(rec.blocked)
        etAllowed.setText(rec.allowed)

        setSpinnerByValue(spinnerImplType, rec.implType)
        setSpinnerByValue(spinnerProtect, rec.protect)
        setSpinnerByValue(spinnerDetect, rec.detect)
        setSpinnerByValue(spinnerRespond, rec.respond)

        setSpinnerByValue(spinnerConfig, rec.cfg)
        setSpinnerByValue(spinnerInfo, rec.info)
        setSpinnerByValue(spinnerAuth, rec.auth)
        setSpinnerByValue(spinnerPersistence, rec.persistence)

        cbTrigger.isChecked = rec.triggerYes
        layoutReviewDate.visibility = if (rec.triggerYes) View.VISIBLE else View.GONE
        etReviewDate.setText(rec.reviewDate)

        // 저장값 우선, 없으면 persistence로 보정
        tvReviewFrequency.text =
            if (rec.reviewFrequency.isNotBlank()) rec.reviewFrequency
            else mapReviewFrequency(rec.persistence)

        // 저장값 우선, 없으면 트리거/날짜로 보정
        tvReviewCurrent.text =
            if (rec.reviewCurrent.isNotBlank()) rec.reviewCurrent
            else if (rec.triggerYes && rec.reviewDate.isNotBlank()) "Review Triggered"
            else "Not Review Triggered"

        setSpinnerByValue(spinnerInitial, rec.initial)
        setSpinnerByValue(spinnerOM, rec.om)

        tvValue.text = rec.value
        tvBurden.text = rec.burden

        tvEfficacyProtect.text = rec.effProtect
        tvEfficacyDetect.text = rec.effDetect
        tvEfficacyRespond.text = rec.effRespond
    }

    private fun updateNavButtons() {
        btnPrev.visibility = if (index > 0) View.VISIBLE else View.GONE
        btnNext.visibility = if (index < list.lastIndex) View.VISIBLE else View.GONE
        btnComplete.visibility = View.VISIBLE
    }

    private fun setSpinnerByValue(sp: Spinner, value: String) {
        val a = sp.adapter ?: return
        if (value.isBlank()) { sp.setSelection(0, false); return }
        val idx = (0 until a.count).firstOrNull { a.getItem(it)?.toString() == value } ?: 0
        sp.setSelection(idx, false)
    }

    private fun mapReviewFrequency(persistence: String): String = when (persistence) {
        "Low" -> "Semiannually"
        "Medium" -> "Biennial"
        "High" -> "When triggered"
        else -> ""
    }

    private fun cmidNumber(cmid: String): Int {
        val m = Regex("""^S-(\d+)$""").find(cmid.trim()) ?: return Int.MAX_VALUE
        return m.groupValues[1].toIntOrNull() ?: Int.MAX_VALUE
    }

    private fun sortByCmidNumber(mList: MutableList<SMethodRecord>) {
        mList.sortBy { cmidNumber(it.cmid) }
    }

    private fun scrollToTop() {
        findViewById<ScrollView>(R.id.scrollRoot)?.smoothScrollTo(0, 0)
    }
}
