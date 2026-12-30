package com.smooth.control

import android.content.Context
import org.json.JSONArray

object ProfileStore {
    private const val PREFS = "smooth_profiles"
    private const val KEY = "profiles"
    private const val SELECTED = "selected"

    fun save(context: Context, profile: GameProfile) {
        val arr = JSONArray(getJson(context))
        // remove existing same name
        val filtered = JSONArray()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            if (o.getString("name") != profile.name) filtered.put(o)
        }
        filtered.put(profile.toJson())
        prefs(context).edit().putString(KEY, filtered.toString()).apply()
    }

    fun list(context: Context): List<GameProfile> {
        val arr = JSONArray(getJson(context))
        val out = mutableListOf<GameProfile>()
        for (i in 0 until arr.length()) out.add(GameProfile.fromJson(arr.getJSONObject(i)))
        return out
    }

    fun select(context: Context, name: String) {
        prefs(context).edit().putString(SELECTED, name).apply()
    }

    fun selected(context: Context): GameProfile? {
        val name = prefs(context).getString(SELECTED, null) ?: return null
        return list(context).firstOrNull { it.name == name }
    }

    fun delete(context: Context, name: String) {
        val arr = JSONArray(getJson(context))
        val filtered = JSONArray()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            if (o.getString("name") != name) filtered.put(o)
        }
        prefs(context).edit().putString(KEY, filtered.toString()).apply()
    }

    private fun getJson(context: Context): String = prefs(context).getString(KEY, "[]") ?: "[]"
    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
