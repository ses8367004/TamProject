package com.example.tamproject

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object PreferenceHelper {
    private const val PREF_NAME = "user_prefs"
    private const val KEY_USER_LIST = "user_id_list"
    private const val KEY_PATHWAY_LIST = "attack_pathway_list"

    fun saveUserList(context: Context, list: List<String>) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = Gson().toJson(list)
        prefs.edit().putString(KEY_USER_LIST, json).apply()
    }

    fun loadUserList(context: Context): MutableList<String> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_USER_LIST, null) ?: return mutableListOf()
        val type = object : TypeToken<MutableList<String>>() {}.type
        return Gson().fromJson(json, type)
    }

    // 🟦 Attack Pathway 리스트 불러오기
    fun loadPathwayList(context: Context, csdsId: String): MutableList<AttackPathway> {
        val gson = Gson()
        val shared = context.getSharedPreferences("TAM_PREF", Context.MODE_PRIVATE)
        val json = shared.getString("PATHWAY_LIST_$csdsId", null)
        val type = object : TypeToken<MutableList<AttackPathway>>() {}.type
        return if (json != null) gson.fromJson(json, type) else mutableListOf()
    }

    fun savePathwayList(context: Context, csdsId: String, list: MutableList<AttackPathway>) {
        val gson = Gson()
        val shared = context.getSharedPreferences("TAM_PREF", Context.MODE_PRIVATE)
        shared.edit().putString("PATHWAY_LIST_$csdsId", gson.toJson(list)).apply()
    }

    fun setTotalCount(context: Context, csdsId: String, count: Int) {
        val prefs = context.getSharedPreferences("TotalCountPrefs", Context.MODE_PRIVATE)
        prefs.edit().putInt(csdsId, count).apply()
    }

    fun getTotalCount(context: Context, csdsId: String): Int? {
        val prefs = context.getSharedPreferences("TotalCountPrefs", Context.MODE_PRIVATE)
        return if (prefs.contains(csdsId)) prefs.getInt(csdsId, 5) else null
    }

    fun saveExploitList(context: Context, csdsId: String, list: List<ExploitSequence>) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val key = "exploit_list_$csdsId"
        val json = Gson().toJson(list)
        prefs.edit().putString(key, json).apply()
    }

    fun loadExploitList(context: Context, csdsId: String): List<ExploitSequence> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val key = "exploit_list_$csdsId"
        val json = prefs.getString(key, null) ?: return emptyList()
        val type = object : TypeToken<List<ExploitSequence>>() {}.type
        return Gson().fromJson(json, type)
    }
}
