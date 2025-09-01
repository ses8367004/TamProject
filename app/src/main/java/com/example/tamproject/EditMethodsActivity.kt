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

class EditMethodsActivity : AppCompatActivity() {

    // ----- 저장 포맷 (생성과 동일) -----
    data class SMethodRecord(
        val cmid: String,
        val methodType: String,                // 항상 "Shared"
        val cmidDescription: String,           // "S-xx-<controlMethod>" 또는 "S-xx"
        val controlMethod: String,
        val detailDesc: String,
        val responsibility: String,            // "", Buyer, Supplier, Shared
        val blocked: String,                   // BL
        val allowed: String,                   // WL
        val implType: String,                  // "", Administrative, Operational, Technical
        val protect: String,                   // "", None, Low, Medium, High
        val detect: String,
        val respond: String,
        val cfg: String,                       // "", None, Low, Medium, High
        val info: String,
        val auth: String,                      // "", 0, 1, 2+
        val persistence: String,               // "", None, Low, Medium, High
        val triggerYes: Boolean,               // Trigger 체크
        val reviewDate: String,                // 자유 입력
        val reviewFrequency: String,           // "", Semiannually, Biennial, When triggered
        val reviewCurrent: String,             // "Not Review Triggered" | "Review Triggered"
        val initial: String,                   // "", Low, Medium, High, Conflict
        val om: String,                        // "", Low, Medium, High, Conflict
        val value: String,                     // 저장값(읽기전용)
        val burden: String,                    // 저장값(읽기전용)
        val effProtect: String,                // 저장값(읽기전용)
        val effDetect: String,                 // 저장값(읽기전용)
        val effRespond: String                 // 저장값(읽기전용)
    )

    // ----- 뷰 참조 -----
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

    private lateinit var btnPrevious: Button
    private lateinit var btnNext: Button
    private lateinit var btnAdd: Button
    private lateinit var btnSave: Button

    // ----- 상태 -----
    private lateinit var csdsId: String
    private val gson = Gson()
    private var list: MutableList<SMethodRecord> = mutableListOf()
    private var index = 0
    private var restoring = false

    // ----- 저장소 -----
    private fun prefs() = getSharedPreferences("SMethods_$csdsId", MODE_PRIVATE)

    private fun loadList(): MutableList<SMethodRecord> {
        val json = prefs().getString("list", "[]") ?: "[]"
        val type = object : TypeToken<MutableList<SMethodRecord>>() {}.type
        return gson.fromJson(json, type) ?: mutableListOf()
    }

    private fun saveList(newList: List<SMethodRecord>) {
        prefs().edit().putString("list", gson.toJson(newList)).apply()
    }

    // ----- 공통 유틸 -----
    private fun parseSeq(cmid: String): Int? =
        Regex("""^S-(\d+)$""").find(cmid.trim())?.groupValues?.get(1)?.toIntOrNull()

    private fun cmidNumber(cmid: String): Int = parseSeq(cmid) ?: Int.MAX_VALUE

    private fun sortByCmidNumber(mList: MutableList<SMethodRecord>) {
        mList.sortBy { cmidNumber(it.cmid) }
    }

    private fun firstIndexBySmallestCmid(): Int =
        list.indices.minByOrNull { cmidNumber(list[it].cmid) } ?: 0

    // ✅ S-01이 없으면 자동으로 빈 레코드 추가(보정)
    private fun ensureS01Exists() {
        if (list.isEmpty()) return
        val minSeq = list.mapNotNull { parseSeq(it.cmid) }.minOrNull() ?: Int.MAX_VALUE
        if (minSeq > 1) {
            val s01 = makeBlankRecord("S-01")
            list.add(s01)
            sortByCmidNumber(list)
            saveList(list) // 저장까지 반영
        }
    }

    private fun makeBlankRecord(cmid: String): SMethodRecord =
        SMethodRecord(
            cmid = cmid,
            methodType = "Shared",
            cmidDescription = cmid,
            controlMethod = "",
            detailDesc = "",
            responsibility = "",
            blocked = "",
            allowed = "",
            implType = "",
            protect = "",
            detect = "",
            respond = "",
            cfg = "",
            info = "",
            auth = "",
            persistence = "",
            triggerYes = false,
            reviewDate = "",
            reviewFrequency = "",
            reviewCurrent = "Not Review Triggered",
            initial = "",
            om = "",
            value = "",
            burden = "",
            effProtect = "",
            effDetect = "",
            effRespond = ""
        )

    // ----- 생명주기 -----
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_methods) // XML id 확인

        csdsId = intent.getStringExtra("csdsId") ?: "C01"
        index = intent.getIntExtra("index", 0).coerceAtLeast(0)

        // Toolbar
        val toolbar: androidx.appcompat.widget.Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        bindViews()
        setUpSpinners()

        // 데이터 로드 + 트림 + 정렬
        list = loadList().map { it.copy(cmid = it.cmid.trim()) }.toMutableList()
        sortByCmidNumber(list)

        if (list.isEmpty()) {
            // 완전 비었으면 S-01부터 시작
            list.add(makeBlankRecord("S-01"))
            saveList(list)
        } else {
            // 🔧 과거에 S-02부터 저장된 경우 자동 보정
            ensureS01Exists()
        }

        // 항상 가장 작은 CMID부터 보이게
        index = firstIndexBySmallestCmid()
        fillForm(list[index])
        updateNavButtons()

        // Control Method → CMID-Desc
        etControlMethod.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (restoring) return
                etCmidDesc.setText(buildCmidDesc(tvCmid.text?.toString().orEmpty(), etControlMethod.text?.toString().orEmpty()))
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Trigger → 날짜/현황
        cbTrigger.setOnCheckedChangeListener { _, _ -> updateReviewCurrentVisibilityAndText() }
        etReviewDate.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { updateReviewCurrentVisibilityAndText() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Persistence → Review Frequency
        spinnerPersistence.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (restoring) return
                tvReviewFrequency.text = mapReviewFrequency(selected(spinnerPersistence))
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // 네비게이션
        btnPrevious.setOnClickListener {
            if (!saveCurrentIntoList()) return@setOnClickListener
            index--
            fillForm(list[index]); updateNavButtons()
        }
        btnNext.setOnClickListener {
            if (!saveCurrentIntoList()) return@setOnClickListener
            index++
            fillForm(list[index]); updateNavButtons()
        }
        btnAdd.setOnClickListener {
            if (!saveCurrentIntoList()) return@setOnClickListener
            // 다음 번호 계산
            val next = nextCmid(list)
            val newRec = makeBlankRecord(next)
            list.add(newRec)
            sortByCmidNumber(list)
            index = list.indexOfFirst { it.cmid == next }.takeIf { it >= 0 } ?: list.lastIndex
            fillForm(list[index]); updateNavButtons()
            Toast.makeText(this, "새 항목이 추가되었습니다.", Toast.LENGTH_SHORT).show()
        }
        btnSave.setOnClickListener {
            if (!saveCurrentIntoList()) return@setOnClickListener
            sortByCmidNumber(list); saveList(list)
            Toast.makeText(this, "수정 내용 저장 완료", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, HomeActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            })
            finish()
        }
    }

    // ----- CMID 유틸 -----
    private fun nextCmid(list: List<SMethodRecord>): String {
        var maxNum = 0
        list.forEach { rec -> maxNum = maxOf(maxNum, parseSeq(rec.cmid) ?: 0) }
        val next = maxNum + 1
        val width = maxOf(2, (parseSeq(list.minByOrNull { cmidNumber(it.cmid) }?.cmid ?: "S-01")?.toString()?.length ?: 2))
        return "S-" + next.toString().padStart(width, '0')
    }

    // ----- 폼 채우기 -----
    private fun fillForm(rec: SMethodRecord) {
        restoring = true
        try {
            tvCmid.text = rec.cmid
            etMethodType.setText("Shared")
            etControlMethod.setText(rec.controlMethod)
            etCmidDesc.setText(rec.cmidDescription)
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
            etReviewDate.setText(rec.reviewDate)
            tvReviewFrequency.text =
                if (rec.reviewFrequency.isNotBlank()) rec.reviewFrequency else mapReviewFrequency(rec.persistence)
            tvReviewCurrent.text = rec.reviewCurrent.ifBlank { "Not Review Triggered" }
            layoutReviewDate.visibility = if (cbTrigger.isChecked) View.VISIBLE else View.GONE

            setSpinnerByValue(spinnerInitial, rec.initial)
            setSpinnerByValue(spinnerOM, rec.om)

            tvValue.text = rec.value
            tvBurden.text = rec.burden
            tvEfficacyProtect.text = rec.effProtect
            tvEfficacyDetect.text = rec.effDetect
            tvEfficacyRespond.text = rec.effRespond
        } finally {
            restoring = false
        }
    }

    // ----- 저장(현재 페이지 -> 리스트) -----
    private fun saveCurrentIntoList(): Boolean {
        if (index !in list.indices) return false
        val cur = list[index]
        val updated = cur.copy(
            methodType = "Shared",
            cmidDescription = buildCmidDesc(tvCmid.text?.toString().orEmpty(), etControlMethod.text?.toString().orEmpty()),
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
            reviewCurrent = tvReviewCurrent.text?.toString()?.takeIf { it.isNotBlank() } ?: "Not Review Triggered",
            initial = selected(spinnerInitial),
            om = selected(spinnerOM),
            value = tvValue.text?.toString().orEmpty(),
            burden = tvBurden.text?.toString().orEmpty(),
            effProtect = tvEfficacyProtect.text?.toString().orEmpty(),
            effDetect = tvEfficacyDetect.text?.toString().orEmpty(),
            effRespond = tvEfficacyRespond.text?.toString().orEmpty()
        )
        list[index] = updated
        return true
    }

    // ----- 기타 유틸 -----
    private fun buildCmidDesc(cmid: String, controlMethod: String): String {
        val c = controlMethod.trim()
        return if (c.isBlank()) cmid else "$cmid-$c"
    }

    private fun selected(sp: Spinner) = sp.selectedItem?.toString()?.trim().orEmpty()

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

    private fun updateReviewCurrentVisibilityAndText() {
        if (cbTrigger.isChecked) {
            layoutReviewDate.visibility = View.VISIBLE
            val triggered = etReviewDate.text?.toString()?.isNotBlank() == true
            tvReviewCurrent.text = if (triggered) "Review Triggered" else "Not Review Triggered"
        } else {
            layoutReviewDate.visibility = View.GONE
            tvReviewCurrent.text = "Not Review Triggered"
        }
    }

    private fun setUpSpinners() {
        fun attach(sp: Spinner, items: List<String>) {
            sp.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, items)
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

        btnPrevious = findViewById(R.id.btnPrevious)
        btnNext = findViewById(R.id.btnNext)
        btnAdd = findViewById(R.id.btnAdd)
        btnSave = findViewById(R.id.btnSave)

        etMethodType.setText("Shared") // 고정
    }

    private fun updateNavButtons() {
        btnPrevious.visibility = if (index > 0) View.VISIBLE else View.GONE
        btnNext.visibility = if (index < list.lastIndex) View.VISIBLE else View.GONE
        btnAdd.visibility = if (index == list.lastIndex) View.VISIBLE else View.GONE
        btnSave.visibility = View.VISIBLE
    }
}
