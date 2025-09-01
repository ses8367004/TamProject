package com.example.tamproject

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.example.tamproject.databinding.ActivityViewCmethodsBinding

class ViewCmethodsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityViewCmethodsBinding

    // 저장된(생성/수정) CMID 정규형 목록: ["C01-M-01", ...]
    private var createdList: List<String> = emptyList()
    private var currentIndex = 0

    // strings.xml 배열 (스피너에 저장된 값 매칭용)
    private lateinit var responsibilityItems: Array<String>
    private lateinit var implTypeItems: Array<String>
    private lateinit var pdrItems: Array<String>
    private lateinit var configItems: Array<String>
    private lateinit var infoItems: Array<String>
    private lateinit var authItems: Array<String>
    private lateinit var persistenceItems: Array<String>
    private lateinit var burdenItems: Array<String>

    // CMID -> (Method Type, Description)  (정규형 키)
    private val cmidData = mapOf(
        "C01-M-01" to ("Engineered" to "물리적 포트 제한"),
        "C01-M-02" to ("Engineered" to "케이블 고정"),
        "C01-M-03" to ("Engineered" to "버튼 사용 제한"),
        "C01-M-04" to ("Engineered" to "활동 계정 부여"),
        "C01-M-05" to ("Engineered" to "하드웨어 RoT (Root of Trust) 적용"),
        "C01-M-06" to ("Engineered" to "원격 시스템 제한"),
        "C01-M-07" to ("Engineered" to "원격 시스템 인증기능 활성화"),
        "C01-M-08" to ("Engineered" to "네트워크 관리 시스템 도입"),
        "C01-M-09" to ("Engineered" to "데이터 패킷 관리 시스템 도입"),
        "C01-M-10" to ("Engineered" to "악성코드 탐지 시스템 도입"),
        "C01-M-11" to ("Engineered" to "특정 USB 승인"),
        "C01-M-12" to ("Engineered" to "메모리 보호 기능 사용"),
        "C01-M-13" to ("Engineered" to "메모리 데이터 암호화"),
        "C01-M-14" to ("Engineered" to "데이터 패킷 암호화"),
        "C01-M-15" to ("Engineered" to "Physical 로그 시스템"),
        "C01-M-16" to ("Engineered" to "Network 로그 시스템"),
        "C01-M-17" to ("Engineered" to "계정 로그 시스템"),
        "C01-M-18" to ("Engineered" to "보안 업데이트")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewCmethodsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ----- Toolbar -----
        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "C Methods 조회"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            // 필요에 따라 돌아갈 곳 지정
            finish()
        }

        // ----- 리소스 배열 로드 -----
        responsibilityItems = resources.getStringArray(R.array.responsibility_items)
        implTypeItems       = resources.getStringArray(R.array.impl_type_items)
        pdrItems            = resources.getStringArray(R.array.pdr_level_items)
        configItems         = resources.getStringArray(R.array.config_level_items)
        infoItems           = resources.getStringArray(R.array.info_level_items)
        authItems           = resources.getStringArray(R.array.auth_level_items)
        persistenceItems    = resources.getStringArray(R.array.persistence_level_items)
        burdenItems         = resources.getStringArray(R.array.burden_level_items)

        // 조회는 읽기 전용: CMID 스피너 제외 전부 비활성화
        setReadOnly()

        // ----- 저장된 CMID 목록 구성 -----
        createdList = buildCreatedList()
        if (createdList.isEmpty()) {
            Toast.makeText(this, "저장된 C Method가 없습니다.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // 표시형 목록으로 스피너 세팅
        val displayList = createdList.map { toDisplayCmid(it) }
        binding.spinnerCmid.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, displayList)

        // 초기 표시: 인텐트로 특정 cmid가 오면 그걸 선택, 없으면 첫 항목
        val initial = intent.getStringExtra("cmid")?.let { normalizeCmid(it) }
        currentIndex = initial?.let { createdList.indexOf(it).takeIf { idx -> idx >= 0 } } ?: 0
        applyCmid(createdList[currentIndex], updateSpinner = true)
        updateNavButtons()
        scrollToTop()

        // CMID 스피너 선택 이동
        binding.spinnerCmid.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                if (pos in createdList.indices && pos != currentIndex) {
                    currentIndex = pos
                    applyCmid(createdList[currentIndex], updateSpinner = false)
                    updateNavButtons()
                    scrollToTop()
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // 이전/다음/완료
        binding.btnPrev.setOnClickListener {
            if (currentIndex > 0) {
                currentIndex--
                applyCmid(createdList[currentIndex], updateSpinner = true)
                updateNavButtons()
                scrollToTop()
            }
        }
        binding.btnNext.setOnClickListener {
            if (currentIndex < createdList.lastIndex) {
                currentIndex++
                applyCmid(createdList[currentIndex], updateSpinner = true)
                updateNavButtons()
                scrollToTop()
            }
        }
        binding.btnComplete.setOnClickListener { finish() }
    }

    // ====== READ ONLY 처리 ======
    private fun setReadOnly() {
        // EditTexts
        binding.etDetailDesc.isEnabled = false
        binding.etBlocked.isEnabled = false
        binding.etAllowed.isEnabled = false
        binding.etReviewDate.isEnabled = false
        binding.etMethodType.isEnabled = false
        binding.etCmidDesc.isEnabled = false

        // Spinners (CMID만 활성)
        listOf(
            binding.spinnerResponsibility, binding.spinnerImplType, binding.spinnerProtect,
            binding.spinnerDetect, binding.spinnerRespond, binding.spinnerConfig,
            binding.spinnerInfo, binding.spinnerAuth, binding.spinnerPersistence,
            binding.spinnerInitial, binding.spinnerOM
        ).forEach { it.isEnabled = false }

        // CheckBox
        binding.cbTrigger.isEnabled = false
    }

    // ====== 표시 적용 ======
    private fun applyCmid(normId: String, updateSpinner: Boolean) {
        val (methodType, desc) = cmidData[normId] ?: ("" to "")
        binding.etMethodType.setText(methodType)
        binding.etCmidDesc.setText(desc)

        // 텍스트류
        binding.etDetailDesc.setText(getStringWithFallback("detailDesc_", normId))
        binding.etBlocked.setText(getStringWithFallback("blocked_", normId))
        binding.etAllowed.setText(getStringWithFallback("allowed_", normId))

        // 스피너류: 저장값으로 선택만 맞춰줌(편집 불가)
        setSelection(binding.spinnerResponsibility, responsibilityItems, getStringWithFallback("responsibility_", normId))
        setSelection(binding.spinnerImplType,       implTypeItems,       getStringWithFallback("implType_", normId))
        setSelection(binding.spinnerProtect,        pdrItems,            getStringWithFallback("protect_", normId))
        setSelection(binding.spinnerDetect,         pdrItems,            getStringWithFallback("detect_", normId))
        setSelection(binding.spinnerRespond,        pdrItems,            getStringWithFallback("respond_", normId))
        setSelection(binding.spinnerConfig,         configItems,         getStringWithFallback("cfg_", normId))
        setSelection(binding.spinnerInfo,           infoItems,           getStringWithFallback("info_", normId))
        setSelection(binding.spinnerAuth,           authItems,           getStringWithFallback("auth_", normId))
        setSelection(binding.spinnerPersistence,    persistenceItems,    getStringWithFallback("persist_", normId))
        setSelection(binding.spinnerInitial,        burdenItems,         getStringWithFallback("initial_", normId))
        setSelection(binding.spinnerOM,             burdenItems,         getStringWithFallback("om_", normId))

        // Trigger/Review 표시
        val trig = getBooleanWithFallback("trigger_", normId, false)
        val date = getStringWithFallback("reviewDate_", normId)
        binding.cbTrigger.isChecked = trig
        binding.layoutReviewDate.visibility = if (trig) View.VISIBLE else View.GONE
        binding.etReviewDate.setText(date)
        binding.tvReviewCurrent.text = if (trig && date.isNotBlank()) "No, Review Triggered" else "Not Reviewed"

        // Review Frequency (Persistence 기반)
        val persistence = getStringWithFallback("persist_", normId).ifBlank { persistenceItems.firstOrNull().orEmpty() }
        binding.tvReviewFrequency.text = frequencyForPersistence(persistence)

        // 상단 CMID 스피너 위치 동기화
        if (updateSpinner) {
            val pos = createdList.indexOf(normId).coerceAtLeast(0)
            binding.spinnerCmid.setSelection(pos, false)
        }
    }

    private fun updateNavButtons() {
        binding.btnPrev.visibility = if (currentIndex > 0) View.VISIBLE else View.GONE
        binding.btnNext.visibility = if (currentIndex < createdList.lastIndex) View.VISIBLE else View.GONE
    }

    private fun scrollToTop() {
        binding.scrollRoot.post { binding.scrollRoot.smoothScrollTo(0, 0) }
    }

    // ====== SharedPreferences & Helpers ======
    private fun prefs() = getSharedPreferences("CMethods", MODE_PRIVATE)

    private fun getStringWithFallback(base: String, normId: String): String {
        val sp = prefs()
        val k1 = base + normId
        sp.getString(k1, null)?.let { if (it.isNotEmpty()) return it }

        // 레거시(표시형 키) 지원 -> 정규형으로 승격
        val k2 = base + toDisplayCmid(normId)
        val v2 = sp.getString(k2, null)
        if (!v2.isNullOrEmpty()) {
            sp.edit().putString(k1, v2).apply()
            return v2
        }
        return ""
    }

    private fun getBooleanWithFallback(base: String, normId: String, default: Boolean): Boolean {
        val sp = prefs()
        val k1 = base + normId
        if (sp.contains(k1)) return sp.getBoolean(k1, default)

        val k2 = base + toDisplayCmid(normId)
        if (sp.contains(k2)) {
            val v = sp.getBoolean(k2, default)
            sp.edit().putBoolean(k1, v).apply()
            return v
        }
        return default
    }

    /** 생성/수정에서 저장된 CMID 목록 조합(정규형으로 정리) */
    private fun buildCreatedList(): List<String> {
        val setFromCreate = prefs().getStringSet("cm_created", emptySet()) ?: emptySet()
        val fromDetailKeys = prefs().all.keys
            .filter { it.startsWith("detailDesc_") }
            .map { it.removePrefix("detailDesc_") }

        return (setFromCreate + fromDetailKeys)
            .map { normalizeCmid(it) }
            .toSet()
            .toList()
            .sorted()
    }

    /** "C01-M-6" / "C01M6" 등 → "C01-M-06" */
    private fun normalizeCmid(id: String): String {
        val re = Regex("""^(C\d+)[-_]?M[-_]?(\d+)$""")
        return re.replace(id.trim()) { m ->
            val head = "${m.groupValues[1]}-M-"
            val num = m.groupValues[2].toInt()
            "%s%02d".format(head, num)
        }
    }

    /** "C01-M-06" → "C01-M-6" 표시형 */
    private fun toDisplayCmid(normId: String): String {
        val re = Regex("""^(C\d+)-M-(\d+)$""")
        return re.replace(normId) { m ->
            val head = "${m.groupValues[1]}-M-"
            val num = m.groupValues[2].toInt()
            "$head$num"
        }
    }

    private fun setSelection(spinner: Spinner, items: Array<String>, saved: String) {
        val idx = items.indexOf(saved)
        spinner.setSelection(if (idx >= 0) idx else 0, false)
    }

    private fun frequencyForPersistence(v: String) = when (v) {
        "Low"    -> "Semiannually"
        "Medium" -> "Biennial"
        "High"   -> "When triggered"
        else     -> ""
    }
}
