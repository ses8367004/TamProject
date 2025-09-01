package com.example.tamproject

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.example.tamproject.databinding.ActivityEditCmethodsBinding

class EditCmethodsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditCmethodsBinding
    private var currentCmid: String? = null
    private var restoring = false

    // 저장된 페이지 탐색
    private var createdList: List<String> = emptyList() // 정규형만
    private var currentIndex: Int = -1

    // 스피너(수정용): "선택" + 전체 CMID
    private lateinit var allCmidList: List<String>    // 정규형
    private lateinit var spinnerItems: List<String>   // ["선택"] + 표시형 전체

    // strings.xml 배열
    private lateinit var responsibilityItems: Array<String>
    private lateinit var implTypeItems: Array<String>
    private lateinit var pdrItems: Array<String>
    private lateinit var configItems: Array<String>
    private lateinit var infoItems: Array<String>
    private lateinit var authItems: Array<String>
    private lateinit var persistenceItems: Array<String>
    private lateinit var burdenItems: Array<String>

    // CMID -> (Method Type, Description) — 정규형 키
    private val cmidData: Map<String, Pair<String, String>> = mapOf(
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
        binding = ActivityEditCmethodsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Toolbar — 항상 이 제목
        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "C Methods 수정"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            val up = Intent(this, EditActivity::class.java).apply {
                putExtra("csdsId", intent.getStringExtra("csdsId") ?: "C01")
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(up); finish()
        }

        // strings.xml 배열 로드
        responsibilityItems = resources.getStringArray(R.array.responsibility_items)
        implTypeItems       = resources.getStringArray(R.array.impl_type_items)
        pdrItems            = resources.getStringArray(R.array.pdr_level_items)
        configItems         = resources.getStringArray(R.array.config_level_items)
        infoItems           = resources.getStringArray(R.array.info_level_items)
        authItems           = resources.getStringArray(R.array.auth_level_items)
        persistenceItems    = resources.getStringArray(R.array.persistence_level_items)
        burdenItems         = resources.getStringArray(R.array.burden_level_items)

        // 스피너 어댑터들
        binding.spinnerResponsibility.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, responsibilityItems)
        binding.spinnerImplType.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, implTypeItems)
        binding.spinnerProtect.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, pdrItems)
        binding.spinnerDetect.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, pdrItems)
        binding.spinnerRespond.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, pdrItems)
        binding.spinnerConfig.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, configItems)
        binding.spinnerInfo.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, infoItems)
        binding.spinnerAuth.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, authItems)
        binding.spinnerPersistence.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, persistenceItems)
        binding.spinnerInitial.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, burdenItems)
        binding.spinnerOM.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, burdenItems)

        // 즉시 저장 리스너
        binding.spinnerResponsibility.onItemSelectedListener = itemSave { pos ->
            currentCmid?.let { saveResponsibility(it, responsibilityItems[pos]) }
        }
        binding.spinnerImplType.onItemSelectedListener = itemSave { pos ->
            currentCmid?.let { saveImplType(it, implTypeItems[pos]) }
        }
        binding.spinnerProtect.onItemSelectedListener = itemSave { pos ->
            currentCmid?.let { saveProtect(it, pdrItems[pos]) }
        }
        binding.spinnerDetect.onItemSelectedListener = itemSave { pos ->
            currentCmid?.let { saveDetect(it, pdrItems[pos]) }
        }
        binding.spinnerRespond.onItemSelectedListener = itemSave { pos ->
            currentCmid?.let { saveRespond(it, pdrItems[pos]) }
        }
        binding.spinnerConfig.onItemSelectedListener = itemSave { pos ->
            currentCmid?.let { saveConfig(it, configItems[pos]) }
        }
        binding.spinnerInfo.onItemSelectedListener = itemSave { pos ->
            currentCmid?.let { saveInfo(it, infoItems[pos]) }
        }
        binding.spinnerAuth.onItemSelectedListener = itemSave { pos ->
            currentCmid?.let { saveAuth(it, authItems[pos]) }
        }
        binding.spinnerPersistence.onItemSelectedListener = itemSave { pos ->
            currentCmid?.let { cmid ->
                val v = persistenceItems[pos]
                savePersistence(cmid, v)
                binding.tvReviewFrequency.text = frequencyForPersistence(v)
            }
        }
        binding.spinnerInitial.onItemSelectedListener = itemSave { pos ->
            currentCmid?.let { saveInitial(it, burdenItems[pos]) }
        }
        binding.spinnerOM.onItemSelectedListener = itemSave { pos ->
            currentCmid?.let { saveOM(it, burdenItems[pos]) }
        }

        binding.etDetailDesc.addTextChangedListener(simpleSave { t ->
            currentCmid?.let { saveDetailDesc(it, t) }
        })
        binding.etBlocked.addTextChangedListener(simpleSave { t ->
            currentCmid?.let { saveBlocked(it, t) }
        })
        binding.etAllowed.addTextChangedListener(simpleSave { t ->
            currentCmid?.let { saveAllowed(it, t) }
        })

        binding.cbTrigger.setOnCheckedChangeListener { _, isChecked ->
            if (restoring) return@setOnCheckedChangeListener
            binding.layoutReviewDate.visibility = if (isChecked) View.VISIBLE else View.GONE
            currentCmid?.let { saveTrigger(it, isChecked) }
            updateReviewCurrentDisplay()
        }
        binding.etReviewDate.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (restoring) return
                currentCmid?.let { saveReviewDate(it, s?.toString().orEmpty()) }
                updateReviewCurrentDisplay()
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // === 스피너: "선택" + 전체 CMID ===
        allCmidList = cmidData.keys.toList().sorted()
        val allCmidDisplay = allCmidList.map { toDisplayCmid(it) }
        spinnerItems = listOf("선택") + allCmidDisplay
        binding.spinnerCmid.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, spinnerItems)

        // 저장된 목록
        createdList = buildCreatedList()

        // 초기 표시는: 저장된 게 있으면 첫 항목, 없으면 "선택"
        if (createdList.isEmpty()) {
            setPlaceholderState()
            restoring = true
            binding.spinnerCmid.setSelection(0, false) // "선택"
            restoring = false
            updateButtonVisibilityForNewPage()
        } else {
            val initial = intent.getStringExtra("cmid")?.let { normalizeCmid(it) } ?: createdList.first()
            currentIndex = createdList.indexOf(initial).takeIf { it >= 0 } ?: 0
            restoring = true
            binding.spinnerCmid.setSelection(allIndexOf(createdList[currentIndex]) + 1, false)
            restoring = false
            applyCmid(createdList[currentIndex])
            updateButtonVisibility()
        }

        // 스피너 선택
        binding.spinnerCmid.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                if (restoring) return
                if (pos == 0) {
                    // 새 페이지(미선택)
                    currentCmid = null
                    setPlaceholderState()
                    updateButtonVisibilityForNewPage()
                    scrollToTop()
                    return
                }
                val selectedNorm = normalizeCmid(spinnerItems[pos])
                if (createdList.contains(selectedNorm)) {
                    // 기존 저장 페이지
                    persistAll()
                    val idx = createdList.indexOf(selectedNorm)
                    goToIndex(idx, updateSpinner = false)
                    scrollToTop()
                } else {
                    // 미저장 CMID → 메타만 채우고 빈 폼
                    currentCmid = selectedNorm
                    setBlankFormWithMeta(selectedNorm)
                    updateButtonVisibilityForNewPage()
                    scrollToTop()
                }
            }
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }

        // 내비 버튼
        binding.btnPrevious.setOnClickListener {
            if (currentIndex > 0) {
                persistAll()
                goToIndex(currentIndex - 1, updateSpinner = true)
                // goToIndex 내에서 scrollToTop 호출됨
            }
        }
        binding.btnNext.setOnClickListener {
            if (currentIndex < createdList.lastIndex) {
                persistAll()
                goToIndex(currentIndex + 1, updateSpinner = true)
            }
        }

        // 추가 → 스피너를 "선택"으로 전환(빈 페이지)
        binding.btnAdd.setOnClickListener {
            persistAll()
            restoring = true
            binding.spinnerCmid.setSelection(0, false)
            restoring = false
            currentCmid = null
            setPlaceholderState()
            updateButtonVisibilityForNewPage()
            scrollToTop()
            Toast.makeText(this, "새 항목을 선택하여 작성하세요.", Toast.LENGTH_SHORT).show()
        }

        // 수정 완료
        binding.btnSave.setOnClickListener {
            persistAll()
            val up = Intent(this, EditActivity::class.java).apply {
                putExtra("csdsId", intent.getStringExtra("csdsId") ?: "C01")
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(up); finish()
        }
    }

    // -------- 페이지 이동 / 표시 --------

    private fun goToIndex(index: Int, updateSpinner: Boolean = true) {
        if (index !in createdList.indices) return
        currentIndex = index
        applyCmid(createdList[currentIndex])
        if (updateSpinner) {
            restoring = true
            binding.spinnerCmid.setSelection(allIndexOf(createdList[currentIndex]) + 1, false)
            restoring = false
        }
        updateButtonVisibility()
        scrollToTop()
    }

    /** 저장된 페이지용 버튼 규칙 */
    private fun updateButtonVisibility() {
        val count = createdList.size
        when {
            count <= 1 -> { // 단일 저장 페이지
                binding.btnPrevious.visibility = View.GONE
                binding.btnNext.visibility = View.GONE
                binding.btnAdd.visibility = View.VISIBLE
                binding.btnSave.visibility = View.VISIBLE
            }
            currentIndex == 0 -> { // 첫 페이지
                binding.btnPrevious.visibility = View.GONE
                binding.btnNext.visibility = View.VISIBLE
                binding.btnAdd.visibility = View.GONE
                binding.btnSave.visibility = View.VISIBLE
            }
            currentIndex == count - 1 -> { // 마지막
                binding.btnPrevious.visibility = View.VISIBLE
                binding.btnNext.visibility = View.GONE
                binding.btnAdd.visibility = View.VISIBLE
                binding.btnSave.visibility = View.VISIBLE
            }
            else -> { // 중간
                binding.btnPrevious.visibility = View.VISIBLE
                binding.btnNext.visibility = View.VISIBLE
                binding.btnAdd.visibility = View.GONE
                binding.btnSave.visibility = View.VISIBLE
            }
        }
    }

    /** 새 페이지(스피너=선택 또는 미저장 CMID)용 버튼 규칙 */
    private fun updateButtonVisibilityForNewPage() {
        binding.btnPrevious.visibility = if (createdList.isNotEmpty()) View.VISIBLE else View.GONE
        binding.btnNext.visibility = View.GONE
        binding.btnAdd.visibility = View.VISIBLE
        binding.btnSave.visibility = View.VISIBLE
    }

    private fun applyCmid(cmidNorm: String) {
        currentCmid = cmidNorm
        restoring = true

        val (methodType, desc) = cmidData[cmidNorm] ?: ("" to "")
        binding.etMethodType.setText(methodType)
        binding.etCmidDesc.setText(desc)

        // 저장값 로드(레거시 키 보정 포함)
        binding.etDetailDesc.setText(getStringWithFallback("detailDesc_", cmidNorm))
        binding.etDetailDesc.setSelection(binding.etDetailDesc.text?.length ?: 0)
        binding.etBlocked.setText(getStringWithFallback("blocked_", cmidNorm))
        binding.etAllowed.setText(getStringWithFallback("allowed_", cmidNorm))

        setSelection(binding.spinnerResponsibility, responsibilityItems, getStringWithFallback("responsibility_", cmidNorm))
        setSelection(binding.spinnerImplType,       implTypeItems,       getStringWithFallback("implType_", cmidNorm))
        setSelection(binding.spinnerProtect,        pdrItems,            getStringWithFallback("protect_", cmidNorm))
        setSelection(binding.spinnerDetect,         pdrItems,            getStringWithFallback("detect_", cmidNorm))
        setSelection(binding.spinnerRespond,        pdrItems,            getStringWithFallback("respond_", cmidNorm))
        setSelection(binding.spinnerConfig,         configItems,         getStringWithFallback("cfg_", cmidNorm))
        setSelection(binding.spinnerInfo,           infoItems,           getStringWithFallback("info_", cmidNorm))
        setSelection(binding.spinnerAuth,           authItems,           getStringWithFallback("auth_", cmidNorm))
        setSelection(binding.spinnerPersistence,    persistenceItems,    getStringWithFallback("persist_", cmidNorm))
        setSelection(binding.spinnerInitial,        burdenItems,         getStringWithFallback("initial_", cmidNorm))
        setSelection(binding.spinnerOM,             burdenItems,         getStringWithFallback("om_", cmidNorm))

        val persistence = getStringWithFallback("persist_", cmidNorm).ifEmpty { persistenceItems.first() }
        binding.tvReviewFrequency.text = frequencyForPersistence(persistence)

        val trig = getBooleanWithFallback("trigger_", cmidNorm, false)
        binding.cbTrigger.isChecked = trig
        binding.layoutReviewDate.visibility = if (trig) View.VISIBLE else View.GONE
        binding.etReviewDate.setText(getStringWithFallback("reviewDate_", cmidNorm))
        updateReviewCurrentDisplay()

        prefs().edit().putString("last_cmid", cmidNorm).apply()
        restoring = false
    }

    private fun setBlankFormWithMeta(cmidNorm: String) {
        restoring = true
        val (methodType, desc) = cmidData[cmidNorm] ?: ("" to "")
        binding.etMethodType.setText(methodType)
        binding.etCmidDesc.setText(desc)

        binding.etDetailDesc.setText("")
        binding.etBlocked.setText("")
        binding.etAllowed.setText("")
        binding.spinnerResponsibility.setSelection(0, false)
        binding.spinnerImplType.setSelection(0, false)
        binding.spinnerProtect.setSelection(0, false)
        binding.spinnerDetect.setSelection(0, false)
        binding.spinnerRespond.setSelection(0, false)
        binding.spinnerConfig.setSelection(0, false)
        binding.spinnerInfo.setSelection(0, false)
        binding.spinnerAuth.setSelection(0, false)
        binding.spinnerPersistence.setSelection(0, false)
        binding.spinnerInitial.setSelection(0, false)
        binding.spinnerOM.setSelection(0, false)
        binding.cbTrigger.isChecked = false
        binding.layoutReviewDate.visibility = View.GONE
        binding.etReviewDate.setText("")
        binding.tvReviewCurrent.text = "Not Reviewed"
        binding.tvReviewFrequency.text = frequencyForPersistence((binding.spinnerPersistence.selectedItem as? String) ?: "")
        restoring = false
    }

    private fun setPlaceholderState() {
        restoring = true
        binding.etMethodType.setText("")
        binding.etCmidDesc.setText("")
        binding.etDetailDesc.setText("")
        binding.etBlocked.setText("")
        binding.etAllowed.setText("")
        binding.spinnerResponsibility.setSelection(0, false)
        binding.spinnerImplType.setSelection(0, false)
        binding.spinnerProtect.setSelection(0, false)
        binding.spinnerDetect.setSelection(0, false)
        binding.spinnerRespond.setSelection(0, false)
        binding.spinnerConfig.setSelection(0, false)
        binding.spinnerInfo.setSelection(0, false)
        binding.spinnerAuth.setSelection(0, false)
        binding.spinnerPersistence.setSelection(0, false)
        binding.spinnerInitial.setSelection(0, false)
        binding.spinnerOM.setSelection(0, false)
        binding.cbTrigger.isChecked = false
        binding.layoutReviewDate.visibility = View.GONE
        binding.etReviewDate.setText("")
        binding.tvReviewCurrent.text = "Not Reviewed"
        binding.tvReviewFrequency.text = ""
        restoring = false
    }

    private fun setSelection(spinner: Spinner, items: Array<String>, saved: String) {
        val idx = items.indexOf(saved)
        spinner.setSelection(if (idx >= 0) idx else 0, false)
    }

    private fun updateReviewCurrentDisplay() {
        val isTriggered = binding.cbTrigger.isChecked
        val hasDate = binding.etReviewDate.text?.isNotBlank() == true
        binding.tvReviewCurrent.text = if (isTriggered && hasDate) "No, Review Triggered" else "Not Reviewed"
    }

    private fun frequencyForPersistence(v: String) = when (v) {
        "Low"    -> "Semiannually"
        "Medium" -> "Biennial"
        "High"   -> "When triggered"
        else     -> ""
    }

    private fun scrollToTop() {
        binding.scrollRoot.post { binding.scrollRoot.smoothScrollTo(0, 0) }
    }

    // 저장
    private fun persistAll() {
        currentCmid?.let { cmidNorm ->
            saveDetailDesc(cmidNorm, binding.etDetailDesc.text?.toString().orEmpty())
            saveBlocked(cmidNorm, binding.etBlocked.text?.toString().orEmpty())
            saveAllowed(cmidNorm, binding.etAllowed.text?.toString().orEmpty())

            (binding.spinnerResponsibility.selectedItem as? String)?.let { saveResponsibility(cmidNorm, it) }
            (binding.spinnerImplType.selectedItem as? String)?.let { saveImplType(cmidNorm, it) }
            (binding.spinnerProtect.selectedItem as? String)?.let { saveProtect(cmidNorm, it) }
            (binding.spinnerDetect.selectedItem as? String)?.let { saveDetect(cmidNorm, it) }
            (binding.spinnerRespond.selectedItem as? String)?.let { saveRespond(cmidNorm, it) }
            (binding.spinnerConfig.selectedItem as? String)?.let { saveConfig(cmidNorm, it) }
            (binding.spinnerInfo.selectedItem as? String)?.let { saveInfo(cmidNorm, it) }
            (binding.spinnerAuth.selectedItem as? String)?.let { saveAuth(cmidNorm, it) }
            (binding.spinnerPersistence.selectedItem as? String)?.let {
                savePersistence(cmidNorm, it); binding.tvReviewFrequency.text = frequencyForPersistence(it)
            }
            (binding.spinnerInitial.selectedItem as? String)?.let { saveInitial(cmidNorm, it) }
            (binding.spinnerOM.selectedItem as? String)?.let { saveOM(cmidNorm, it) }

            saveTrigger(cmidNorm, binding.cbTrigger.isChecked)
            saveReviewDate(cmidNorm, binding.etReviewDate.text?.toString().orEmpty())

            markCmidCreated(cmidNorm)
            createdList = buildCreatedList()
            prefs().edit().putString("last_cmid", cmidNorm).apply()
        }
    }

    // 공통 유틸
    private fun itemSave(block: (pos: Int) -> Unit) =
        object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                if (!restoring) block(pos)
            }
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }

    private fun simpleSave(block: (String) -> Unit) =
        object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { block(s?.toString().orEmpty()) }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        }

    // CMID 변환/색인
    private fun normalizeCmid(id: String): String {
        val re = Regex("""^(C\d+)[-_]?M[-_]?(\d+)$""")
        return re.replace(id.trim()) { m ->
            val head = "${m.groupValues[1]}-M-"
            val num = m.groupValues[2].toInt()
            "%s%02d".format(head, num)
        }
    }
    private fun toDisplayCmid(normId: String): String {
        val re = Regex("""^(C\d+)-M-(\d+)$""")
        return re.replace(normId) { m ->
            val head = "${m.groupValues[1]}-M-"
            val num = m.groupValues[2].toInt()
            "$head$num"
        }
    }
    private fun allIndexOf(normId: String): Int = allCmidList.indexOf(normId)

    // SharedPreferences
    private fun prefs() = getSharedPreferences("CMethods", MODE_PRIVATE)

    private fun saveDetailDesc(cmid: String, v: String) { prefs().edit().putString("detailDesc_$cmid", v).apply() }
    private fun saveResponsibility(cmid: String, v: String) { prefs().edit().putString("responsibility_$cmid", v).apply() }
    private fun saveBlocked(cmid: String, v: String) { prefs().edit().putString("blocked_$cmid", v).apply() }
    private fun saveAllowed(cmid: String, v: String) { prefs().edit().putString("allowed_$cmid", v).apply() }
    private fun saveImplType(cmid: String, v: String) { prefs().edit().putString("implType_$cmid", v).apply() }
    private fun saveProtect(cmid: String, v: String) { prefs().edit().putString("protect_$cmid", v).apply() }
    private fun saveDetect(cmid: String, v: String) { prefs().edit().putString("detect_$cmid", v).apply() }
    private fun saveRespond(cmid: String, v: String) { prefs().edit().putString("respond_$cmid", v).apply() }
    private fun saveConfig(cmid: String, v: String) { prefs().edit().putString("cfg_$cmid", v).apply() }
    private fun saveInfo(cmid: String, v: String) { prefs().edit().putString("info_$cmid", v).apply() }
    private fun saveAuth(cmid: String, v: String) { prefs().edit().putString("auth_$cmid", v).apply() }
    private fun savePersistence(cmid: String, v: String) { prefs().edit().putString("persist_$cmid", v).apply() }
    private fun saveInitial(cmid: String, v: String) { prefs().edit().putString("initial_$cmid", v).apply() }
    private fun saveOM(cmid: String, v: String) { prefs().edit().putString("om_$cmid", v).apply() }
    private fun saveTrigger(cmid: String, enabled: Boolean) { prefs().edit().putBoolean("trigger_$cmid", enabled).apply() }
    private fun saveReviewDate(cmid: String, v: String) { prefs().edit().putString("reviewDate_$cmid", v).apply() }

    private fun getStringWithFallback(base: String, normId: String): String {
        val sp = prefs()
        val k1 = base + normId
        val v1 = sp.getString(k1, null)
        if (!v1.isNullOrEmpty()) return v1

        val k2 = base + toDisplayCmid(normId) // 예: detailDesc_C01-M-6
        val v2 = sp.getString(k2, null)
        if (!v2.isNullOrEmpty()) {
            sp.edit().putString(k1, v2).apply() // 정규형으로 승격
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

    private fun buildCreatedList(): List<String> {
        val setFromCreate = prefs().getStringSet("cm_created", emptySet()) ?: emptySet()
        val fromKeys = prefs().all.keys
            .filter { it.startsWith("detailDesc_") }
            .map { it.removePrefix("detailDesc_") }
        val merged = (setFromCreate + fromKeys).map { normalizeCmid(it) }.toSet()
        return merged.toList().sorted()
    }

    private fun markCmidCreated(cmidNorm: String) {
        val set = (prefs().getStringSet("cm_created", emptySet()) ?: emptySet()).toMutableSet()
        set.add(cmidNorm)
        prefs().edit().putStringSet("cm_created", set).apply()
    }

    override fun onPause() {
        super.onPause()
        persistAll()
    }
}
