package com.example.tamproject

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class DeleteHomeActivity : AppCompatActivity() {
    private lateinit var adapter: UserListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_delete_home)

        UserSession.userIdList = PreferenceHelper.loadUserList(this)

        val mode = intent.getStringExtra("mode") ?: "삭제"

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = mode
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
            finish()
        }

        val recycler = findViewById<RecyclerView>(R.id.recyclerUserList)
        recycler.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = false
            reverseLayout = false
        }

        adapter = UserListAdapter(UserSession.userIdList) { selectedId, position ->
            showDeleteDialog(selectedId, position)
        }

        recycler.adapter = adapter
    }

    private fun showDeleteDialog(userId: String, position: Int) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_confirm_delete, null)
        val alertDialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        val btnConfirm = dialogView.findViewById<Button>(R.id.btnYes)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnNo)

        btnConfirm.setOnClickListener {
            // 1. 리스트에서 제거
            UserSession.userIdList.removeAt(position)
            PreferenceHelper.saveUserList(this, UserSession.userIdList)

            // 2. 🔥 SharedPreferences에서 해당 AttackPathway 데이터도 삭제
            val prefs = getSharedPreferences("TAM_PREF", Context.MODE_PRIVATE)
            prefs.edit().remove("PATHWAY_LIST_$userId").apply()

            adapter.notifyDataSetChanged()
            alertDialog.dismiss()
        }

        btnCancel.setOnClickListener {
            alertDialog.dismiss()
        }

        alertDialog.show()
    }
}