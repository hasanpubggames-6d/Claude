package com.smooth.control

import org.json.JSONArray
import org.json.JSONObject

data class ButtonMapping(
    val label: String,
    val keyCode: Int,
    val x: Int,
    val y: Int
)

data class GameProfile(
    val name: String,
    val packageName: String,
    val buttons: List<ButtonMapping>
) {
    fun toJson(): JSONObject {
        val arr = JSONArray()
        buttons.forEach { b ->
            arr.put(JSONObject().apply {
                put("label", b.label); put("keyCode", b.keyCode); put("x", b.x); put("y", b.y)
            })
        }
        return JSONObject().apply {
            put("name", name); put("packageName", packageName); put("buttons", arr)
        }
    }

    companion object {
        fun fromJson(o: JSONObject): GameProfile {
            val arr = o.getJSONArray("buttons")
            val list = mutableListOf<ButtonMapping>()
            for (i in 0 until arr.length()) {
                val b = arr.getJSONObject(i)
                list.add(ButtonMapping(b.getString("label"), b.getInt("keyCode"), b.getInt("x"), b.getInt("y")))
            }
            return GameProfile(o.getString("name"), o.getString("packageName"), list)
        }
    }
}
