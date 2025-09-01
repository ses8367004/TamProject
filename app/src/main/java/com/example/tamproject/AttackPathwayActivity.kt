package com.example.tamproject

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.Toolbar
import androidx.appcompat.app.AppCompatActivity
import com.example.tamproject.databinding.ActivityAttackPathwayBinding

class AttackPathwayActivity : AppCompatActivity() {


    private lateinit var binding: ActivityAttackPathwayBinding// 뷰 바인딩 및 전달받는 값 초기화
    private lateinit var csdsId: String // 상위 CSDS ID
    private lateinit var pathwayNumber: String // 자동 생성된 경로 번호 (예: A01, A02)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAttackPathwayBinding.inflate(layoutInflater)
        setContentView(binding.root)

        csdsId = intent.getStringExtra("csdsId") ?: "C01"

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        pathwayNumber = generateNextPathwayNumber()
        binding.tvPathwayNumber.text = pathwayNumber

        setSpinnerFromResource()

        binding.spinnerPhysicalInterface.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                    updateInterfaceId()
                }

                override fun onNothingSelected(parent: AdapterView<*>) {}
            }

        // 다음 버튼 → 저장 후 새로운 빈 페이지로
        binding.btnNext.setOnClickListener {
            if (saveCurrentPathway()) {
                val intent = Intent(this, AttackPathwayActivity::class.java)
                intent.putExtra("csdsId", csdsId)
                startActivity(intent)
                finish()
            }
        }

        // 완료 버튼 → 저장 후 WriteActivity로 이동
        binding.btnComplete.setOnClickListener {
            if (saveCurrentPathway()) {
                val intent = Intent(this, WriteActivity::class.java)
                intent.putExtra("csdsId", csdsId)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                startActivity(intent)
                finish() // 현재 화면 종료
            }
        }
    }

    private fun generateNextPathwayNumber(): String {
        val list = PreferenceHelper.loadPathwayList(this, csdsId)

        val usedNumbers = list.mapNotNull {
            it.pathwayNumber.removePrefix("A").toIntOrNull()
        }.sorted()

        var nextNum = 1
        for (num in usedNumbers) {
            if (num != nextNum) break
            nextNum++
        }

        return "A%02d".format(nextNum)
    }

    private fun updateInterfaceId() {
        val interfaceValue = binding.spinnerPhysicalInterface.selectedItem?.toString() ?: return
        if (interfaceValue == "선택") {
            binding.tvInterfaceId.text = ""
            return
        }

        val list = PreferenceHelper.loadPathwayList(this, csdsId)
        val countSameCombo = list.count {
            it.interfaceId.startsWith("$csdsId-$interfaceValue")
        }

        val nextIndex = countSameCombo + 1
        val interfaceId = "$csdsId-$interfaceValue-$nextIndex"
        binding.tvInterfaceId.text = interfaceId
    }

    private fun saveCurrentPathway(): Boolean {
        val selectedVector = binding.spinnerAttackVector.selectedItem?.toString() ?: ""
        val physicalInterface = binding.spinnerPhysicalInterface.selectedItem?.toString() ?: ""
        val protocol = binding.spinnerProtocol.selectedItem?.toString() ?: ""

        if (selectedVector == "선택" || physicalInterface == "선택" || protocol == "선택") {
            Toast.makeText(this, "모든 항목을 선택해주세요.", Toast.LENGTH_SHORT).show()
            return false
        }

        val logicalPorts = binding.etLogicalPorts.text.toString()
        val interfaceId = binding.tvInterfaceId.text.toString()
        val connections = binding.etInterfacingConn.text.toString()
        val description = binding.etPathwayDesc.text.toString()

        val data = AttackPathway(
            pathwayNumber,
            selectedVector,
            physicalInterface,
            protocol,
            logicalPorts,
            interfaceId,
            connections,
            description
        )

        val list = PreferenceHelper.loadPathwayList(this, csdsId)
        list.add(data)
        PreferenceHelper.savePathwayList(this, csdsId, list)

        Toast.makeText(this, "저장되었습니다", Toast.LENGTH_SHORT).show()
        return true
    }

    private fun setSpinnerFromResource() {
        fun createCustomAdapter(items: MutableList<String>): ArrayAdapter<String> {
            return object : ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                items
            ) {
                override fun isEnabled(position: Int): Boolean = position != 0
                override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                    val view = super.getDropDownView(position, convertView, parent) as TextView
                    view.setTextColor(if (position == 0) android.graphics.Color.GRAY else android.graphics.Color.BLACK)
                    return view
                }
            }
        }

        val attackVectorList = resources.getStringArray(R.array.attack_vector_items).toMutableList()
        attackVectorList.add(0, "선택")
        binding.spinnerAttackVector.adapter = createCustomAdapter(attackVectorList).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        binding.spinnerAttackVector.setSelection(0)

        val physicalList = resources.getStringArray(R.array.physical_interface_items).toMutableList()
        physicalList.add(0, "선택")
        binding.spinnerPhysicalInterface.adapter = createCustomAdapter(physicalList).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        binding.spinnerPhysicalInterface.setSelection(0)

        val protocolList = resources.getStringArray(R.array.spinner_protocol_items).toMutableList()
        protocolList.add(0, "선택")
        binding.spinnerProtocol.adapter = createCustomAdapter(protocolList).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        binding.spinnerProtocol.setSelection(0)
    }
}

// 데이터 클래스는 그대로 사용
data class AttackPathway(
    val pathwayNumber: String,
    val attackVector: String,
    val physicalInterface: String,
    val protocol: String,
    val logicalPorts: String,
    val interfaceId: String,
    val interfacingConn: String,
    val description: String
)
