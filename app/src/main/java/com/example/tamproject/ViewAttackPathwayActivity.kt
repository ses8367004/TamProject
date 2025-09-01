package com.example.tamproject

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.example.tamproject.databinding.ActivityViewAttackPathwayBinding

class ViewAttackPathwayActivity : AppCompatActivity() {

    private lateinit var binding: ActivityViewAttackPathwayBinding
    private lateinit var csdsId: String
    private var index: Int = -1
    private var isEdited: Boolean = false
    private lateinit var list: MutableList<AttackPathway>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewAttackPathwayBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ----- 인텐트 파라미터 -----
        csdsId = intent.getStringExtra("csdsId") ?: return finish()
        index = intent.getIntExtra("index", -1)
        isEdited = intent.getBooleanExtra("isEdited", false)
        if (index == -1) return finish()

        // ----- 데이터 로드 -----
        list = PreferenceHelper.loadPathwayList(this, csdsId)
        if (index !in list.indices) return finish()
        val data = list[index]

        // ----- UI 초기화 -----
        setupToolbar()
        setSpinnerFromResource()
        populateFields(data)
        disableAllInputs()  // 읽기 전용

        // ----- 버튼 가시성 (조회 완료는 항상 표시) -----
        binding.btnComplete.visibility = View.VISIBLE
        binding.btnNext.visibility = if (index < list.size - 1) View.VISIBLE else View.GONE
        binding.btnPrev.visibility = if (index > 0) View.VISIBLE else View.GONE

        // ----- 버튼 리스너 -----
        binding.btnNext.setOnClickListener {
            val i = Intent(this, ViewAttackPathwayActivity::class.java).apply {
                putExtra("csdsId", csdsId)
                putExtra("index", index + 1)
                putExtra("isEdited", isEdited)
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(i)
            finish()
        }

        binding.btnPrev.setOnClickListener {
            val i = Intent(this, ViewAttackPathwayActivity::class.java).apply {
                putExtra("csdsId", csdsId)
                putExtra("index", index - 1)
                putExtra("isEdited", isEdited)
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(i)
            finish()
        }

        binding.btnComplete.setOnClickListener {
            // ViewActivity로 돌아감 (백스택으로 복귀)
            finish()
        }
    }

    private fun setupToolbar() {
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Attack Pathway 조회"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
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
    }

    private fun getSpinnerIndex(spinner: Spinner, value: String): Int {
        for (i in 0 until spinner.count) {
            val item = spinner.getItemAtPosition(i)?.toString() ?: continue
            if (item.equals(value, ignoreCase = true)) return i
        }
        return 0
    }

    private fun disableAllInputs() {
        binding.etLogicalPorts.isEnabled = false
        binding.etInterfacingConn.isEnabled = false
        binding.etPathwayDesc.isEnabled = false
        binding.spinnerAttackVector.isEnabled = false
        binding.spinnerPhysicalInterface.isEnabled = false
        binding.spinnerProtocol.isEnabled = false
        // ✅ 조회 완료는 항상 표시해야 하므로 여기서 숨기지 않음
        // binding.btnComplete.visibility = View.GONE  <-- 제거
    }

    private fun setSpinnerFromResource() {
        fun createReadOnlyAdapter(items: MutableList<String>): ArrayAdapter<String> {
            return object : ArrayAdapter<String>(
                this, android.R.layout.simple_spinner_item, items
            ) {
                override fun isEnabled(position: Int): Boolean = false
                override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                    val view = super.getDropDownView(position, convertView, parent) as TextView
                    view.setTextColor(android.graphics.Color.GRAY)
                    return view
                }
            }.apply {
                setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            }
        }

        val attackVectorList = resources.getStringArray(R.array.attack_vector_items).toMutableList().apply {
            add(0, "선택")
        }
        binding.spinnerAttackVector.adapter = createReadOnlyAdapter(attackVectorList)

        val physicalList = resources.getStringArray(R.array.physical_interface_items).toMutableList().apply {
            add(0, "선택")
        }
        binding.spinnerPhysicalInterface.adapter = createReadOnlyAdapter(physicalList)

        val protocolList = resources.getStringArray(R.array.spinner_protocol_items).toMutableList().apply {
            add(0, "선택")
        }
        binding.spinnerProtocol.adapter = createReadOnlyAdapter(protocolList)
    }
}
