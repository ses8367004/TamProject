package com.example.tamproject

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.tamproject.databinding.ActivityAllocatemethodsBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class AllocateMethodsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAllocatemethodsBinding
    private lateinit var csdsId: String

    // Exploit 페이지 원자료
    private data class ExploitUi(
        val objNo: String,
        val attackPathways: String,
        val mechanismDescription: String
    )

    // 스피너에 쓸 최종 항목 (E##.A##.N#.설명한줄)
    private data class ExploitChoice(
        val objNo: String,
        val aCode: String,
        val nCode: String,
        val descLine: String
    )

    // 저장용 레코드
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

    private var choices: List<ExploitChoice> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAllocatemethodsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Allocate Methods 생성"
            setDisplayHomeAsUpEnabled(true)
        }
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        csdsId = intent.getStringExtra("csdsId") ?: "C01"

        // Target Levels: 선택, A~E
        val targetItems = try {
            resources.getStringArray(R.array.target_level_items).toList()
        } catch (_: Exception) {
            listOf("선택", "A", "B", "C", "D", "E")
        }
        val targetAdapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, targetItems)
        binding.spinnerTargetProtect.adapter = targetAdapter
        binding.spinnerTargetDetect.adapter = targetAdapter
        binding.spinnerTargetRR.adapter = targetAdapter
        binding.spinnerTargetProtect.setSelection(0, false)
        binding.spinnerTargetDetect.setSelection(0, false)
        binding.spinnerTargetRR.setSelection(0, false)

        // 초기 점수/수량 표기
        binding.tvScoreProtect.text = "0.00"
        binding.tvScoreDetect.text = "0.00"
        binding.tvScoreRR.text = "0.00"
        binding.tvQtyProtect.text = "0"
        binding.tvQtyDetect.text = "0"
        binding.tvQtyRR.text = "0"
        binding.spinnerResidual.text = "Yes"

        // Exploit 목록 로드 → 스피너
        val uiList = loadExploitUiList()
        choices = uiList.flatMap { buildChoicesFrom(it) }

        if (choices.isEmpty()) {
            binding.spinnerExploitSequence.adapter = ArrayAdapter(
                this, android.R.layout.simple_spinner_dropdown_item,
                listOf("등록된 Exploit Sequence 없음")
            )
            binding.spinnerExploitSequence.isEnabled = false
            binding.tvAttackPathway.text = ""
            binding.etBasisDescription.setText("")
        } else {
            val labels = mutableListOf("선택")
            labels += choices.map { c ->
                val keyword = firstWord(c.descLine)
                "${c.objNo}.${c.aCode}.${c.nCode}.${keyword}"
            }

            binding.spinnerExploitSequence.adapter =
                ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, labels)

            binding.spinnerExploitSequence.setSelection(0, false)
            binding.tvAttackPathway.text = ""
            binding.etBasisDescription.setText("")

            binding.spinnerExploitSequence.onItemSelectedListener =
                object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(
                        parent: AdapterView<*>?, view: View?, position: Int, id: Long
                    ) {
                        if (position == 0) {
                            binding.tvAttackPathway.text = ""
                            binding.etBasisDescription.setText("")
                            return
                        }
                        val picked = choices.getOrNull(position - 1) ?: return
                        binding.tvAttackPathway.text = picked.aCode
                        binding.etBasisDescription.setText(picked.descLine)
                    }
                    override fun onNothingSelected(parent: AdapterView<*>?) {}
                }
        }

        // Security Control Methods
        val methodIdOptions = mutableListOf("선택")
        val functionOptions = listOf("선택", "Protect", "Detect", "R/R")
        fun newAdapter(items: List<String>) =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, items)
        binding.spinnerCmAId.adapter = newAdapter(methodIdOptions)
        binding.spinnerCmAFunction.adapter = newAdapter(functionOptions)
        binding.spinnerCmAId.tag = "methodSpinner"

        // CM 행 동적 추가
        var nextLabel = 'B'
        binding.btnAddCmRow.setOnClickListener {
            val label = "CM $nextLabel"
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
                text = label
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                setTextAppearance(this@AllocateMethodsActivity, R.style.LabelStyle)
            }
            val spMethod = Spinner(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 2f)
                adapter = newAdapter(methodIdOptions)
                tag = "methodSpinner"
            }
            val spacer = View(this).apply {
                layoutParams = LinearLayout.LayoutParams(dp(8), LinearLayout.LayoutParams.WRAP_CONTENT)
            }
            val spFunc = Spinner(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.5f)
                adapter = newAdapter(functionOptions)
            }
            row.addView(tv)
            row.addView(spMethod)
            row.addView(spacer)
            row.addView(spFunc)
            binding.llCmContainer.addView(row)
            if (nextLabel < 'Z') nextLabel++
        }

        // 추가(초기화)
        binding.btnAdd.setOnClickListener {
            clearForm()
            Toast.makeText(this, "새 항목을 입력하세요.", Toast.LENGTH_SHORT).show()
        }

        // 저장 후 Home 으로 이동
        binding.btnSave.setOnClickListener {
            val rec = buildRecordFromUi()
            if (rec == null) {
                Toast.makeText(this, "Exploit Sequence를 먼저 선택하세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val list = loadAllocateRecords().toMutableList()
            list.add(rec)
            saveAllocateRecords(list)
            Toast.makeText(this, "저장 완료", Toast.LENGTH_SHORT).show()

            // ✅ HomeActivity로 복귀
            val i = Intent(this, HomeActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(i)
            finish()
        }
    }

    // ---------------- Exploit 데이터 로딩/가공 ----------------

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
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(this, "Exploit Sequence 로드 실패: ${e.message}", Toast.LENGTH_SHORT).show()
        emptyList()
    }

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
        return when (v) {
            is String -> v
            is Number -> v.toString()
            else -> v.toString()
        }
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    // ---------------- 추가/저장 헬퍼 ----------------

    private fun clearForm() {
        if (binding.spinnerExploitSequence.isEnabled) {
            binding.spinnerExploitSequence.setSelection(0, false)
        }
        binding.tvAttackPathway.text = ""
        binding.etBasisDescription.setText("")
        binding.spinnerResidual.text = "Yes"
        binding.spinnerTargetProtect.setSelection(0, false)
        binding.spinnerTargetDetect.setSelection(0, false)
        binding.spinnerTargetRR.setSelection(0, false)
        binding.tvScoreProtect.text = "0.00"
        binding.tvScoreDetect.text = "0.00"
        binding.tvScoreRR.text = "0.00"
        binding.tvQtyProtect.text = "0"
        binding.tvQtyDetect.text = "0"
        binding.tvQtyRR.text = "0"
    }

    private fun buildRecordFromUi(): AllocateRecord? {
        val pos = binding.spinnerExploitSequence.selectedItemPosition
        if (pos <= 0) return null
        val picked = choices[pos - 1]
        val label = "${picked.objNo}.${picked.aCode}.${picked.nCode}.${firstWord(picked.descLine)}"
        return AllocateRecord(
            csdsId = csdsId,
            objNo = picked.objNo,
            attackPathway = picked.aCode,
            mechNo = picked.nCode,
            labelForList = label,
            basisDescription = binding.etBasisDescription.text?.toString().orEmpty(),
            targetProtect = binding.spinnerTargetProtect.selectedItem?.toString() ?: "선택",
            targetDetect  = binding.spinnerTargetDetect.selectedItem?.toString() ?: "선택",
            targetRR      = binding.spinnerTargetRR.selectedItem?.toString() ?: "선택",
            residualPresent = binding.spinnerResidual.text?.toString() ?: "Yes",
            scoreProtect = binding.tvScoreProtect.text?.toString().orEmpty(),
            scoreDetect  = binding.tvScoreDetect.text?.toString().orEmpty(),
            scoreRR      = binding.tvScoreRR.text?.toString().orEmpty(),
            qtyProtect = binding.tvQtyProtect.text?.toString().orEmpty(),
            qtyDetect  = binding.tvQtyDetect.text?.toString().orEmpty(),
            qtyRR      = binding.tvQtyRR.text?.toString().orEmpty()
        )
    }

    private fun allocPrefs() = getSharedPreferences("AllocateMethods_$csdsId", MODE_PRIVATE)

    private fun loadAllocateRecords(): List<AllocateRecord> {
        val json = allocPrefs().getString("list", "[]") ?: "[]"
        val type = object : TypeToken<List<AllocateRecord>>() {}.type
        return Gson().fromJson(json, type)
    }

    private fun saveAllocateRecords(list: List<AllocateRecord>) {
        val json = Gson().toJson(list)
        allocPrefs().edit().putString("list", json).apply()
    }
}
