package com.example.tamproject

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.tamproject.databinding.ActivityViewAllocatemethodsBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ViewAllocatemethodsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityViewAllocatemethodsBinding
    private lateinit var csdsId: String

    // 생성/수정과 동일한 저장 모델
    private data class AllocateRecord(
        val csdsId: String,
        val objNo: String,
        val attackPathway: String,
        val mechNo: String,
        val labelForList: String,
        val basisDescription: String,
        val targetProtect: String,
        val targetDetect: String,
        val targetRR: String,
        val residualPresent: String,
        val scoreProtect: String,
        val scoreDetect: String,
        val scoreRR: String,
        val qtyProtect: String,
        val qtyDetect: String,
        val qtyRR: String
    )

    // Exploit 소스 → 스피너 표시용
    private data class ExploitUi(
        val objNo: String,
        val attackPathways: String,
        val mechanismDescription: String
    )
    private data class ExploitChoice(
        val objNo: String,
        val aCode: String,
        val nCode: String,
        val descLine: String
    )

    private var records = mutableListOf<AllocateRecord>()
    private var choices = mutableListOf<ExploitChoice>()
    private var index = 0
    private var restoring = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewAllocatemethodsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Allocate Methods 조회"
            setDisplayHomeAsUpEnabled(true)
        }
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        // 전달값
        csdsId = intent.getStringExtra("csdsId") ?: "C01"
        index = intent.getIntExtra("am_index", 0).coerceAtLeast(0)

        // 읽기 전용 세팅
        makeReadOnly()

        // Target 스피너 어댑터(비활성 상태로 값만 보여주기)
        val targetItems = try {
            resources.getStringArray(R.array.target_level_items).toList()
        } catch (_: Exception) { listOf("선택", "A", "B", "C", "D", "E") }
        val targetAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, targetItems)
        binding.spinnerTargetProtect.adapter = targetAdapter
        binding.spinnerTargetDetect.adapter  = targetAdapter
        binding.spinnerTargetRR.adapter      = targetAdapter

        // Exploit 선택 스피너(표시용)
        val uiList = loadExploitUiList()
        choices.clear()
        choices.addAll(uiList.flatMap { buildChoicesFrom(it) })
        setUpExploitSpinner(choices) // 비활성화되어 있어도 selection은 표시됨

        // 데이터 로드
        records = loadAllocateRecords().toMutableList()
        if (records.isEmpty()) {
            Toast.makeText(this, "저장된 Allocate Methods가 없습니다.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        if (index !in records.indices) index = 0

        // 첫 페이지 채우기
        fillPage(records[index], applyExploitSpinner = true)

        // 버튼
        installNavButtons()
    }

    // ───────── 읽기 전용 처리 ─────────
    private fun makeReadOnly() {
        // Spinner들 비활성화
        binding.spinnerExploitSequence.isEnabled = false
        binding.spinnerExploitSequence.isClickable = false

        binding.spinnerTargetProtect.isEnabled = false
        binding.spinnerTargetProtect.isClickable = false
        binding.spinnerTargetDetect.isEnabled = false
        binding.spinnerTargetDetect.isClickable = false
        binding.spinnerTargetRR.isEnabled = false
        binding.spinnerTargetRR.isClickable = false

        // EditText 읽기 전용
        binding.etBasisDescription.isFocusable = false
        binding.etBasisDescription.isFocusableInTouchMode = false
        binding.etBasisDescription.isClickable = false
        binding.etBasisDescription.isLongClickable = false

        // CM 영역의 스피너도 비활성(표시만)
        binding.spinnerCmAId.isEnabled = false
        binding.spinnerCmAId.isClickable = false
        binding.spinnerCmAFunction.isEnabled = false
        binding.spinnerCmAFunction.isClickable = false

        // CM A의 어댑터 간단히 연결(값 표시용)
        val simple = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("선택"))
        binding.spinnerCmAId.adapter = simple
        binding.spinnerCmAFunction.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("선택", "Protect", "Detect", "R/R"))
    }

    // ───────── 버튼/네비 ─────────
    private fun installNavButtons() {
        updateNavButtons()

        binding.btnPrev.setOnClickListener {
            index--
            fillPage(records[index], applyExploitSpinner = true)
            updateNavButtons()
        }
        binding.btnNext.setOnClickListener {
            index++
            fillPage(records[index], applyExploitSpinner = true)
            updateNavButtons()
        }
        binding.btnComplete.setOnClickListener {
            // 홈으로 복귀
            startActivity(Intent(this, HomeActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            })
            finish()
        }
    }

    private fun updateNavButtons() {
        binding.btnPrev.visibility = if (index > 0) View.VISIBLE else View.GONE
        binding.btnNext.visibility = if (index < records.lastIndex) View.VISIBLE else View.GONE
        // btnComplete는 항상 보임 (XML 기본값 유지)
    }

    // ───────── 페이지 바인딩 ─────────
    private fun fillPage(rec: AllocateRecord, applyExploitSpinner: Boolean) {
        restoring = true
        try {
            // Exploit 스피너 selection 계산
            val pos = choices.indexOfFirst {
                it.objNo == rec.objNo && it.aCode == rec.attackPathway && it.nCode == rec.mechNo
            }
            val selectIdx = if (pos >= 0) pos + 1 else {
                // choices에 없으면 임시 항목 만들어도 됨(표시 목적)
                val temp = ExploitChoice(rec.objNo, rec.attackPathway, rec.mechNo,
                    rec.basisDescription.ifBlank { rec.labelForList })
                choices.add(0, temp)
                setUpExploitSpinner(choices)
                1
            }
            if (applyExploitSpinner) binding.spinnerExploitSequence.setSelection(selectIdx, false)

            binding.tvAttackPathway.text = rec.attackPathway
            binding.etBasisDescription.setText(rec.basisDescription)

            // Target 레벨
            setSpinnerByText(binding.spinnerTargetProtect, rec.targetProtect.ifBlank { "선택" })
            setSpinnerByText(binding.spinnerTargetDetect,  rec.targetDetect.ifBlank { "선택" })
            setSpinnerByText(binding.spinnerTargetRR,      rec.targetRR.ifBlank { "선택" })

            // 점수/수량/Residual
            binding.tvScoreProtect.text = rec.scoreProtect.ifBlank { "0.00" }
            binding.tvScoreDetect.text  = rec.scoreDetect.ifBlank { "0.00" }
            binding.tvScoreRR.text      = rec.scoreRR.ifBlank { "0.00" }
            binding.tvQtyProtect.text   = rec.qtyProtect.ifBlank { "0" }
            binding.tvQtyDetect.text    = rec.qtyDetect.ifBlank { "0" }
            binding.tvQtyRR.text        = rec.qtyRR.ifBlank { "0" }
            binding.spinnerResidual.text = rec.residualPresent.ifBlank { "Yes" }

            // CM은 저장 포맷에 값이 없으므로 초기값 그대로 표시(위에서 비활성+어댑터 연결)
        } finally { restoring = false }
    }

    // ───────── Exploit 스피너(표시용) ─────────
    private fun setUpExploitSpinner(list: List<ExploitChoice>) {
        val labels = mutableListOf("선택") +
                list.map { "${it.objNo}.${it.aCode}.${it.nCode}.${firstWord(it.descLine)}" }
        binding.spinnerExploitSequence.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, labels)
        // 읽기 전용이므로 onItemSelected 리스너는 불필요
    }

    // ───────── 저장소/소스 로딩 ─────────
    private fun allocPrefs() = getSharedPreferences("AllocateMethods_${csdsId}", MODE_PRIVATE)

    private fun loadAllocateRecords(): List<AllocateRecord> {
        val json = allocPrefs().getString("list", "[]") ?: "[]"
        val type = object : TypeToken<List<AllocateRecord>>() {}.type
        return Gson().fromJson<List<AllocateRecord>?>(json, type) ?: emptyList()
    }

    private fun loadExploitUiList(): List<ExploitUi> = try {
        val raw = PreferenceHelper.loadExploitList(this, csdsId)
        val gson = Gson()
        val type = object : TypeToken<List<Map<String, Any?>>>() {}.type
        val maps: List<Map<String, Any?>> = gson.fromJson(gson.toJson(raw), type)
        maps.mapNotNull { m ->
            val objNo = pickString(m, "objNo", "obj_no", "obj", "objId", "obj_id", "objno")
                .removeSuffix(".").trim()
            if (objNo.isBlank()) return@mapNotNull null
            val attack = pickString(
                m,
                "applicableAttackPathways", "applicableAttackPathway",
                "attackPathways", "attackPathway", "pathways", "pathway"
            ).trim()
            val mech = pickString(
                m,
                "mechanismDescription", "exploitMechanismDescription",
                "basisDescription", "description", "basis"
            ).trim()
            ExploitUi(objNo = objNo, attackPathways = attack, mechanismDescription = mech)
        }
    } catch (_: Exception) { emptyList() }

    private fun buildChoicesFrom(ui: ExploitUi): List<ExploitChoice> {
        val out = mutableListOf<ExploitChoice>()
        val lineRegex = Regex("""^\s*(A\d{2})\.(N\d+)\s*-\s*(.+)$""")
        val parsed = ui.mechanismDescription.lines().mapNotNull { line ->
            val m = lineRegex.find(line) ?: return@mapNotNull null
            val a = m.groupValues[1]
            val n = m.groupValues[2]
            val desc = m.groupValues[3].trim()
            ExploitChoice(ui.objNo, a, n, desc)
        }
        out += parsed
        if (out.isEmpty()) {
            val aCodes = splitAttackCodes(ui.attackPathways).ifEmpty { listOf("A00") }
            val desc = firstNonBlankAfterDash(ui.mechanismDescription)
            aCodes.forEach { a -> out += ExploitChoice(ui.objNo, a, "N1", desc) }
        }
        return out
    }

    // ───────── 유틸 ─────────
    private fun setSpinnerByText(sp: Spinner, value: String) {
        val a = sp.adapter ?: return
        val i = (0 until a.count).firstOrNull { a.getItem(it)?.toString() == value } ?: 0
        sp.setSelection(i, false)
    }

    private fun splitAttackCodes(attack: String): List<String> =
        attack.split(',', '/', ';', ' ', '\n', '\t')
            .map { it.trim() }
            .filter { it.matches(Regex("^A\\d{2}$")) }
            .distinct()

    private fun firstNonBlankAfterDash(text: String): String {
        text.lines().forEach { line ->
            val idx = line.indexOf('-')
            val picked = if (idx >= 0 && idx + 1 < line.length)
                line.substring(idx + 1).trim()
            else line.trim()
            if (picked.isNotBlank()) return picked
        }
        return text.trim()
    }

    private fun firstWord(s: String): String {
        val t = s.trim()
        val idx = t.indexOf(' ')
        val head = if (idx >= 0) t.substring(0, idx) else t
        return head.replace(Regex("""[,\.\(\)\[\]"']"""), "")
    }

    private fun pickString(source: Map<String, Any?>, vararg candidates: String): String {
        val key = source.keys.firstOrNull { k ->
            candidates.any { c -> k.equals(c, true) || k.contains(c, true) }
        } ?: return ""
        val v = source[key] ?: return ""
        return when (v) { is String -> v; is Number -> v.toString(); else -> v.toString() }
    }
}
