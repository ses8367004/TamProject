package com.example.tamproject

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.example.tamproject.databinding.ActivityEditAttackPathwayBinding

class EditAttackPathwayActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditAttackPathwayBinding
    private lateinit var csdsId: String
    private var editIndex: Int = -1
    private var totalCount: Int = 0
    private lateinit var currentData: AttackPathway
    private var isInitialLoad = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditAttackPathwayBinding.inflate(layoutInflater)
        setContentView(binding.root)

        csdsId = intent.getStringExtra("csdsId") ?: return finish()
        editIndex = intent.getIntExtra("index", -1)
        totalCount = intent.getIntExtra("totalCount", 0)
        if (editIndex == -1) return finish()

        val pathwayList = PreferenceHelper.loadPathwayList(this, csdsId)

        // 끝에 비어있는 placeholder가 있으면, 현재 편집 항목이 아니면 제거
        val last = pathwayList.lastOrNull()
        if (last != null && isEmptyPathway(last)) {
            if (editIndex != pathwayList.lastIndex) {
                pathwayList.removeAt(pathwayList.lastIndex)
                PreferenceHelper.savePathwayList(this, csdsId, pathwayList)
            }
        }

        totalCount = pathwayList.size
        if (editIndex >= totalCount) return finish()
        currentData = pathwayList[editIndex]

        setupToolbar()
        setSpinnerFromResource()
        populateFields(currentData)

        // 물리 인터페이스 선택 변경 시 인터페이스 ID 재계산
        binding.spinnerPhysicalInterface.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                if (isInitialLoad) return
                updateInterfaceId()
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        // ---- 버튼 가시성/텍스트 ----
        binding.btnPrev.visibility = if (editIndex > 0) View.VISIBLE else View.GONE
        binding.btnNext.apply {
            text = "다음"
            visibility = if (editIndex < pathwayList.lastIndex) View.VISIBLE else View.GONE
        }
        binding.btnAdd.visibility  = if (editIndex == pathwayList.lastIndex) View.VISIBLE else View.GONE
        binding.btnSave.visibility = View.VISIBLE        // ✅ 첫 페이지 포함 항상 노출

        // ---- 버튼 동작 ----
        binding.btnNext.setOnClickListener {
            saveCurrentPage(pathwayList)    // 현재 페이지 저장
            // 다음 페이지로 이동
            val intent = Intent(this, EditAttackPathwayActivity::class.java).apply {
                putExtra("csdsId", csdsId)
                putExtra("index", editIndex + 1)
                putExtra("totalCount", pathwayList.size)
            }
            startActivity(intent)
            finish()
        }

        binding.btnPrev.setOnClickListener {
            saveCurrentPage(pathwayList)    // 이전으로 가기 전 현재 페이지 저장(선택)
            val intent = Intent(this, EditAttackPathwayActivity::class.java).apply {
                putExtra("csdsId", csdsId)
                putExtra("index", editIndex - 1)
                putExtra("totalCount", totalCount)
            }
            startActivity(intent)
            finish()
        }

        binding.btnAdd.setOnClickListener {
            // 마지막 페이지에서 새 항목 추가
            val newNumber = "A%02d".format(totalCount + 1)
            val newData = AttackPathway(
                newNumber, "선택", "선택", "선택", "", "", "", ""
            )
            pathwayList.add(newData)
            PreferenceHelper.savePathwayList(this, csdsId, pathwayList)

            val intent = Intent(this, EditAttackPathwayActivity::class.java).apply {
                putExtra("csdsId", csdsId)
                putExtra("index", pathwayList.lastIndex)
                putExtra("totalCount", pathwayList.size)
            }
            startActivity(intent)
            finish()
        }

        binding.btnSave.setOnClickListener {
            saveCurrentPage(pathwayList)
            Toast.makeText(this, "수정이 완료되었습니다.", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun saveCurrentPage(pathwayList: MutableList<AttackPathway>) {
        val updated = AttackPathway(
            currentData.pathwayNumber,
            binding.spinnerAttackVector.selectedItem.toString(),
            binding.spinnerPhysicalInterface.selectedItem.toString(),
            binding.spinnerProtocol.selectedItem.toString(),
            binding.etLogicalPorts.text.toString(),
            binding.tvInterfaceId.text.toString(),
            binding.etInterfacingConn.text.toString(),
            binding.etPathwayDesc.text.toString()
        )
        pathwayList[editIndex] = updated
        PreferenceHelper.savePathwayList(this, csdsId, pathwayList)
    }

    private fun isEmptyPathway(pathway: AttackPathway): Boolean {
        return pathway.attackVector == "선택" &&
                pathway.physicalInterface == "선택" &&
                pathway.protocol == "선택" &&
                pathway.logicalPorts.trim().isEmpty() &&
                pathway.interfaceId.trim().isEmpty() &&
                pathway.interfacingConn.trim().isEmpty() &&
                pathway.description.trim().isEmpty()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.apply {
            title = "Attack Pathway 수정"
            setDisplayHomeAsUpEnabled(true)
        }
        toolbar.setNavigationOnClickListener { finish() }
    }

    private fun populateFields(data: AttackPathway) {
        binding.tvPathwayNumber.text = data.pathwayNumber
        binding.etLogicalPorts.setText(data.logicalPorts)
        binding.tvInterfaceId.text = data.interfaceId
        binding.etInterfacingConn.setText(data.interfacingConn)
        binding.etPathwayDesc.setText(data.description)

        binding.spinnerAttackVector.setSelection(getSpinnerIndex(binding.spinnerAttackVector, data.attackVector))
        binding.spinnerPhysicalInterface.setSelection(getSpinnerIndex(binding.spinnerPhysicalInterface, data.physicalInterface))
        binding.spinnerProtocol.setSelection(getSpinnerIndex(binding.spinnerProtocol, data.protocol))

        isInitialLoad = false
        updateInterfaceId()
    }

    private fun getSpinnerIndex(spinner: Spinner, value: String): Int {
        for (i in 0 until spinner.count) {
            val item = spinner.getItemAtPosition(i)?.toString()?.trim()?.lowercase()
            val target = value.trim().lowercase()
            if (item == target) return i
        }
        return 0
    }

    private fun updateInterfaceId() {
        val selectedInterface = binding.spinnerPhysicalInterface.selectedItem?.toString() ?: return
        if (selectedInterface == "선택") {
            binding.tvInterfaceId.text = ""
            return
        }
        val list = PreferenceHelper.loadPathwayList(this, csdsId)
        // 같은 Physical Interface를 가진 앞선 항목 개수
        val sameBefore = list.take(editIndex).count { it.physicalInterface == selectedInterface }
        val index = sameBefore + 1
        binding.tvInterfaceId.text = "$csdsId-$selectedInterface-$index"
    }

    private fun setSpinnerFromResource() {
        fun createCustomAdapter(items: MutableList<String>): ArrayAdapter<String> =
            object : ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, items) {
                override fun isEnabled(position: Int): Boolean = position != 0
                override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                    val view = super.getDropDownView(position, convertView, parent) as TextView
                    view.setTextColor(if (position == 0) android.graphics.Color.GRAY else android.graphics.Color.BLACK)
                    return view
                }
            }.also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        val attackVectorList = resources.getStringArray(R.array.attack_vector_items).toMutableList().apply { add(0, "선택") }
        binding.spinnerAttackVector.adapter = createCustomAdapter(attackVectorList)

        val physicalList = resources.getStringArray(R.array.physical_interface_items).toMutableList().apply { add(0, "선택") }
        binding.spinnerPhysicalInterface.adapter = createCustomAdapter(physicalList)

        val protocolList = resources.getStringArray(R.array.spinner_protocol_items).toMutableList().apply { add(0, "선택") }
        binding.spinnerProtocol.adapter = createCustomAdapter(protocolList)
    }
}
