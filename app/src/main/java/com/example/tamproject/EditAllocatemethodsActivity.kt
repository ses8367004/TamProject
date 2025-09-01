package com.example.tamproject

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.tamproject.databinding.ActivityEditAllocatemethodsBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class EditAllocatemethodsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditAllocatemethodsBinding
    private lateinit var csdsId: String

    // ── 생성 페이지와 동일한 저장 모델 ──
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

    // Exploit 소스 → 스피너용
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

    private var choices = mutableListOf<ExploitChoice>()
    private var records = mutableListOf<AllocateRecord>()
    private var index = 0
    private var restoring = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // ✅ 반드시 activity_edit_allocatemethods.xml 과 매칭되는 바인딩 사용
        binding = ActivityEditAllocatemethodsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Allocate Methods 수정"
            setDisplayHomeAsUpEnabled(true)
        }
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        // 전달값
        csdsId = intent.getStringExtra("csdsId") ?: "C01"
        index = intent.getIntExtra("am_index", 0).coerceAtLeast(0)

        // Target Levels
        val targetItems = try {
            resources.getStringArray(R.array.target_level_items).toList()
        } catch (_: Exception) { listOf("선택", "A", "B", "C", "D", "E") }
        val targetAdapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, targetItems)
        binding.spinnerTargetProtect.adapter = targetAdapter
        binding.spinnerTargetDetect.adapter  = targetAdapter
        binding.spinnerTargetRR.adapter      = targetAdapter

        // 기본값 표기
        applyDefaults()

        // Exploit 스피너 옵션 구성
        val uiList = loadExploitUiList()
        choices.clear()
        choices.addAll(uiList.flatMap { buildChoicesFrom(it) })
        setUpExploitSpinner(choices)

        // 저장 목록 로드 (생성과 동일 저장소/키)
        records = loadAllocateRecords().toMutableList()

        if (records.isEmpty()) {
            // 저장이 없으면 초기 상태로만 보여주고, '추가'로 생성 화면 이동하도록 유도
            Toast.makeText(this, "저장된 항목이 없어 초기 상태로 편집합니다. '추가' 버튼으로 생성하세요.", Toast.LENGTH_SHORT).show()
            fillFormWithDefaults()
            installNavButtons(emptyMode = true)
            return
        }

        if (index !in records.indices) index = 0
        fillForm(records[index], applyExploitSpinner = true)
        installNavButtons(emptyMode = false)
    }

    // ── 네비 버튼 ──
    private fun installNavButtons(emptyMode: Boolean) {
        val btnPrevious: Button = findViewById(R.id.btnPrevious)
        val btnNext: Button     = findViewById(R.id.btnNext)
        val btnAdd: Button      = findViewById(R.id.btnAdd)
        val btnSave: Button     = findViewById(R.id.btnSave)

        btnSave.visibility = View.VISIBLE

        if (emptyMode) {
            btnPrevious.visibility = View.GONE
            btnNext.visibility = View.GONE
            btnAdd.visibility = View.VISIBLE
        } else {
            updateNavButtons(btnPrevious, btnNext, btnAdd)
        }

        btnPrevious.setOnClickListener {
            if (!saveCurrentInto(records[index])) return@setOnClickListener
            index--
            fillForm(records[index], applyExploitSpinner = true)
            updateNavButtons(btnPrevious, btnNext, btnAdd)
        }
        btnNext.setOnClickListener {
            if (!saveCurrentInto(records[index])) return@setOnClickListener
            index++
            fillForm(records[index], applyExploitSpinner = true)
            updateNavButtons(btnPrevious, btnNext, btnAdd)
        }
        btnAdd.setOnClickListener {
            // 생성 페이지로 이동
            startActivity(Intent(this, AllocateMethodsActivity::class.java).apply {
                putExtra("csdsId", csdsId)
            })
            finish()
        }
        btnSave.setOnClickListener {
            if (records.isEmpty()) {
                Toast.makeText(this, "생성된 항목이 없습니다. '추가'로 새 항목을 만들어주세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!saveCurrentInto(records[index])) return@setOnClickListener
            saveAllocateRecords(records)
            Toast.makeText(this, "수정 내용 저장 완료", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, HomeActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            })
            finish()
        }
    }

    private fun updateNavButtons(btnPrevious: Button, btnNext: Button, btnAdd: Button) {
        btnPrevious.visibility = if (index > 0) View.VISIBLE else View.GONE
        btnNext.visibility     = if (index < records.lastIndex) View.VISIBLE else View.GONE
        btnAdd.visibility      = if (index == records.lastIndex) View.VISIBLE else View.GONE
    }

    // ── Exploit 스피너 ──
    private fun setUpExploitSpinner(list: List<ExploitChoice>) {
        val labels = mutableListOf("선택") +
                list.map { "${it.objNo}.${it.aCode}.${it.nCode}.${firstWord(it.descLine)}" }

        binding.spinnerExploitSequence.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, labels)

        binding.spinnerExploitSequence.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    if (restoring) return
                    if (position == 0) {
                        binding.tvAttackPathway.text = ""
                        binding.etBasisDescription.setText("")
                        return
                    }
                    val picked = list.getOrNull(position - 1) ?: return
                    binding.tvAttackPathway.text = picked.aCode
                    if (binding.etBasisDescription.text.isNullOrBlank()) {
                        binding.etBasisDescription.setText(picked.descLine)
                    }
                }
                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
    }

    // ── 폼 채우기/기본값/저장 ──
    private fun applyDefaults() {
        binding.tvScoreProtect.text = "0.00"
        binding.tvScoreDetect.text  = "0.00"
        binding.tvScoreRR.text      = "0.00"
        binding.tvQtyProtect.text   = "0"
        binding.tvQtyDetect.text    = "0"
        binding.tvQtyRR.text        = "0"
        binding.spinnerResidual.text = "Yes"   // XML에서 TextView임
    }

    private fun fillFormWithDefaults() {
        restoring = true
        try {
            binding.spinnerExploitSequence.setSelection(0, false)
            binding.tvAttackPathway.text = ""
            binding.etBasisDescription.setText("")
            setSpinnerByText(binding.spinnerTargetProtect, "선택")
            setSpinnerByText(binding.spinnerTargetDetect,  "선택")
            setSpinnerByText(binding.spinnerTargetRR,      "선택")
            applyDefaults()
            rebuildCmRowsPlaceholder()
        } finally { restoring = false }
    }

    private fun fillForm(rec: AllocateRecord, applyExploitSpinner: Boolean) {
        restoring = true
        try {
            // 저장된 (objNo, A, N)이 choices에 없다면 임시 choice 생성 후 선택
            val pos = choices.indexOfFirst { it.objNo == rec.objNo && it.aCode == rec.attackPathway && it.nCode == rec.mechNo }
            val selectIdx = if (pos >= 0) pos + 1 else {
                val temp = ExploitChoice(rec.objNo, rec.attackPathway, rec.mechNo,
                    rec.basisDescription.ifBlank { rec.labelForList })
                choices.add(0, temp)
                setUpExploitSpinner(choices)
                1
            }
            if (applyExploitSpinner) binding.spinnerExploitSequence.setSelection(selectIdx, false)

            binding.tvAttackPathway.text = rec.attackPathway
            binding.etBasisDescription.setText(rec.basisDescription)
            binding.spinnerResidual.text = rec.residualPresent.ifBlank { "Yes" }

            setSpinnerByText(binding.spinnerTargetProtect, rec.targetProtect.ifBlank { "선택" })
            setSpinnerByText(binding.spinnerTargetDetect,  rec.targetDetect.ifBlank { "선택" })
            setSpinnerByText(binding.spinnerTargetRR,      rec.targetRR.ifBlank { "선택" })

            binding.tvScoreProtect.text = rec.scoreProtect.ifBlank { "0.00" }
            binding.tvScoreDetect.text  = rec.scoreDetect.ifBlank { "0.00" }
            binding.tvScoreRR.text      = rec.scoreRR.ifBlank { "0.00" }
            binding.tvQtyProtect.text   = rec.qtyProtect.ifBlank { "0" }
            binding.tvQtyDetect.text    = rec.qtyDetect.ifBlank { "0" }
            binding.tvQtyRR.text        = rec.qtyRR.ifBlank { "0" }

            rebuildCmRowsPlaceholder() // CM은 표시만
        } finally { restoring = false }
    }

    private fun saveCurrentInto(cur: AllocateRecord): Boolean {
        val pos = binding.spinnerExploitSequence.selectedItemPosition
        val picked = if (pos > 0) choices[pos - 1] else null

        val updated = cur.copy(
            objNo = picked?.objNo ?: cur.objNo,
            attackPathway = picked?.aCode ?: cur.attackPathway,
            mechNo = picked?.nCode ?: cur.mechNo,
            labelForList = picked?.let {
                "${it.objNo}.${it.aCode}.${it.nCode}.${firstWord(it.descLine)}"
            } ?: cur.labelForList,
            basisDescription = binding.etBasisDescription.text?.toString().orEmpty(),
            targetProtect = selectedText(binding.spinnerTargetProtect).ifBlank { "선택" },
            targetDetect  = selectedText(binding.spinnerTargetDetect).ifBlank { "선택" },
            targetRR      = selectedText(binding.spinnerTargetRR).ifBlank { "선택" },
            residualPresent = binding.spinnerResidual.text?.toString().orEmpty().ifBlank { "Yes" },
            scoreProtect  = binding.tvScoreProtect.text?.toString().orEmpty(),
            scoreDetect   = binding.tvScoreDetect.text?.toString().orEmpty(),
            scoreRR       = binding.tvScoreRR.text?.toString().orEmpty(),
            qtyProtect    = binding.tvQtyProtect.text?.toString().orEmpty(),
            qtyDetect     = binding.tvQtyDetect.text?.toString().orEmpty(),
            qtyRR         = binding.tvQtyRR.text?.toString().orEmpty()
        )
        records[index] = updated
        return true
    }

    // ── CM(표시만) ──
    private fun rebuildCmRowsPlaceholder() {
        binding.llCmContainer.removeAllViews()

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(4), 0, dp(4))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        val tv = TextView(this).apply {
            text = "CM A"
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setTextAppearance(this@EditAllocatemethodsActivity, R.style.LabelStyle)
        }
        val methodAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("선택"))
        val funcAdapter   = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("선택", "Protect", "Detect", "R/R"))

        val spMethod = Spinner(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 2f)
            adapter = methodAdapter; tag = "methodSpinner"
        }
        val spacer = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(8), LinearLayout.LayoutParams.WRAP_CONTENT)
        }
        val spFunc = Spinner(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.5f)
            adapter = funcAdapter; tag = "funcSpinner"
        }
        row.addView(tv); row.addView(spMethod); row.addView(spacer); row.addView(spFunc)
        binding.llCmContainer.addView(row)

        binding.btnAddCmRow.setOnClickListener {
            Toast.makeText(this, "CM은 생성 데이터 포맷에 저장되지 않아 표시만 합니다.", Toast.LENGTH_SHORT).show()
        }
    }

    // ── Exploit 데이터 로딩 ──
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

    private fun splitAttackCodes(attack: String): List<String> =
        attack.split(',', '/', ';', ' ', '\n', '\t')
            .map { it.trim() }.filter { it.matches(Regex("^A\\d{2}$")) }.distinct()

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

    // ── 저장소 (생성과 동일) ──
    private fun allocPrefs() = getSharedPreferences("AllocateMethods_${csdsId}", MODE_PRIVATE)
    private fun loadAllocateRecords(): List<AllocateRecord> {
        val json = allocPrefs().getString("list", "[]") ?: "[]"
        val type = object : TypeToken<List<AllocateRecord>>() {}.type
        return Gson().fromJson<List<AllocateRecord>?>(json, type) ?: emptyList()
    }
    private fun saveAllocateRecords(list: List<AllocateRecord>) {
        allocPrefs().edit().putString("list", Gson().toJson(list)).apply()
    }

    // ── 공통 유틸 ──
    private fun setSpinnerByText(sp: Spinner, value: String) {
        if (value.isBlank()) { sp.setSelection(0, false); return }
        val a = sp.adapter ?: return
        val i = (0 until a.count).firstOrNull { a.getItem(it)?.toString() == value } ?: 0
        sp.setSelection(i, false)
    }
    private fun selectedText(sp: Spinner): String = sp.selectedItem?.toString().orEmpty()
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
