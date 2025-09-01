package com.example.tamproject

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.example.tamproject.databinding.ActivityCmethodsBinding

class CmethodsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCmethodsBinding
    private var currentCmid: String? = null      // 정규형(C01-M-06)로 저장
    private var restoring = false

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
        binding = ActivityCmethodsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Toolbar
        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "C Methods 생성"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            val i = Intent(this, HomeActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(i); finish()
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

        // 스피너 어댑터(공통)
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

        // 즉시 저장 리스너(선택된 CMID가 있을 때만 저장)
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

        // Trigger/Date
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

        // CMID 스피너 — strings.xml의 cmid_placeholder 사용(첫 항목 "선택")
        val cmidDisplayList = resources.getStringArray(R.array.cmid_placeholder).toList()
        binding.spinnerCmid.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, cmidDisplayList)

        // 항상 "선택" + 빈 페이지로 시작
        restoring = true
        binding.spinnerCmid.setSelection(0, false)
        setPlaceholderState()
        restoring = false

        // CMID 선택 리스너
        binding.spinnerCmid.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                if (restoring) return
                if (pos == 0) {
                    // "선택" 상태 → 완전 빈 화면
                    currentCmid = null
                    setPlaceholderState()
                    return
                }
                val selectedDisp = cmidDisplayList[pos]      // 예: C01-M-6
                val norm = normalizeCmid(selectedDisp)       // 예: C01-M-06
                currentCmid = norm

                // 메타는 자동 채움, 나머지 입력은 빈 값으로
                val (methodType, desc) = cmidData[norm] ?: ("" to "")
                restoring = true
                binding.etMethodType.setText(methodType)
                binding.etCmidDesc.setText(desc)
                setFormUserInputsBlank()
                restoring = false
            }
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }

        // 버튼 — 추가: 저장 후 완전 초기화 + 스크롤 맨 위
        binding.btnAdd.setOnClickListener {
            if (!saveAllForCurrent()) {
                Toast.makeText(this, "CMID를 먼저 선택하세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            restoring = true
            currentCmid = null
            binding.spinnerCmid.setSelection(0, false) // "선택"
            setPlaceholderState()
            restoring = false
            scrollToTop()
        }

        // 버튼 — 저장: 저장 후 홈으로
        binding.btnSave.setOnClickListener {
            if (saveAllForCurrent()) {
                val i = Intent(this, HomeActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                }
                startActivity(i); finish()
            } else {
                Toast.makeText(this, "CMID를 먼저 선택하세요.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // -------- 공통 유틸 --------

    private fun scrollToTop() {
        binding.scrollRoot.post { binding.scrollRoot.smoothScrollTo(0, 0) }
    }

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

    private fun setFormUserInputsBlank() {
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
        binding.tvReviewFrequency.text =
            frequencyForPersistence((binding.spinnerPersistence.selectedItem as? String) ?: "")
    }

    private fun setPlaceholderState() {
        binding.etMethodType.setText("")
        binding.etCmidDesc.setText("")
        setFormUserInputsBlank()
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

    // 저장소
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

    // 현재 선택 저장 + 생성목록/마지막 기록
    private fun saveAllForCurrent(): Boolean {
        val cmid = currentCmid ?: return false

        saveDetailDesc(cmid, binding.etDetailDesc.text?.toString().orEmpty())
        (binding.spinnerResponsibility.selectedItem as? String)?.let { saveResponsibility(cmid, it) }
        saveBlocked(cmid, binding.etBlocked.text?.toString().orEmpty())
        saveAllowed(cmid, binding.etAllowed.text?.toString().orEmpty())

        (binding.spinnerImplType.selectedItem as? String)?.let { saveImplType(cmid, it) }
        (binding.spinnerProtect.selectedItem as? String)?.let { saveProtect(cmid, it) }
        (binding.spinnerDetect.selectedItem as? String)?.let { saveDetect(cmid, it) }
        (binding.spinnerRespond.selectedItem as? String)?.let { saveRespond(cmid, it) }
        (binding.spinnerConfig.selectedItem as? String)?.let { saveConfig(cmid, it) }
        (binding.spinnerInfo.selectedItem as? String)?.let { saveInfo(cmid, it) }
        (binding.spinnerAuth.selectedItem as? String)?.let { saveAuth(cmid, it) }
        (binding.spinnerPersistence.selectedItem as? String)?.let {
            savePersistence(cmid, it); binding.tvReviewFrequency.text = frequencyForPersistence(it)
        }
        (binding.spinnerInitial.selectedItem as? String)?.let { saveInitial(cmid, it) }
        (binding.spinnerOM.selectedItem as? String)?.let { saveOM(cmid, it) }

        saveTrigger(cmid, binding.cbTrigger.isChecked)
        saveReviewDate(cmid, binding.etReviewDate.text?.toString().orEmpty())

        markCmidCreated(cmid)
        prefs().edit().putString("last_cmid", cmid).apply()
        return true
    }

    private fun markCmidCreated(cmid: String) {
        val set = (prefs().getStringSet("cm_created", emptySet()) ?: emptySet()).toMutableSet()
        set.add(cmid)
        prefs().edit().putStringSet("cm_created", set).apply()
    }

    // CMID 변환
    private fun normalizeCmid(id: String): String {
        val re = Regex("""^(C\d+)[-_]?M[-_]?(\d+)$""")
        return re.replace(id.trim()) { m ->
            val head = "${m.groupValues[1]}-M-"
            val num = m.groupValues[2].toInt()
            "%s%02d".format(head, num)
        }
    }

    override fun onPause() {
        super.onPause()
        saveAllForCurrent()
    }
}
