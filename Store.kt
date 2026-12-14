package com.imranalam.kharchabook

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Kharcha(val id: Long, val title: String, val amount: Double, val date: String)

class Store(context: Context) {
    private val prefs = context.getSharedPreferences("kharcha", Context.MODE_PRIVATE)

    fun load(): List<Kharcha> {
        val array = JSONArray(prefs.getString("list", "[]"))
        return List(array.length()) { i ->
            val o = array.getJSONObject(i)
            Kharcha(o.getLong("id"), o.getString("title"), o.getDouble("amount"), o.getString("date"))
        }
    }

    fun save(list: List<Kharcha>) {
        val array = JSONArray()
        list.forEach {
            array.put(
                JSONObject().put("id", it.id).put("title", it.title)
                    .put("amount", it.amount).put("date", it.date)
            )
        }
        prefs.edit().putString("list", array.toString()).apply()
    }
}
