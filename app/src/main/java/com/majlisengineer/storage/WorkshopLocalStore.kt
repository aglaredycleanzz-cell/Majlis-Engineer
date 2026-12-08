package com.majlisengineer

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class WorkshopLocalStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        "ford_workshop",
        Context.MODE_PRIVATE
    )

    fun loadServiceRecords(): List<ServiceRecord> {
        val raw = preferences.getString("service_records", "[]") ?: "[]"
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    add(
                        ServiceRecord(
                            date = item.optString("date"),
                            title = item.optString("title"),
                            mileage = item.optString("mileage"),
                            note = item.optString("note")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveServiceRecords(records: List<ServiceRecord>) {
        val array = JSONArray()
        records.forEach { record ->
            array.put(
                JSONObject()
                    .put("date", record.date)
                    .put("title", record.title)
                    .put("mileage", record.mileage)
                    .put("note", record.note)
            )
        }
        preferences.edit().putString("service_records", array.toString()).apply()
    }

    fun loadCheckedTasks(): List<String> =
        loadDelimitedValues("checked_tasks")

    fun saveCheckedTasks(tasks: List<String>) {
        saveDelimitedValues("checked_tasks", tasks)
    }

    fun loadEnabledModifications(): List<String> =
        loadDelimitedValues("enabled_mods")

    fun saveEnabledModifications(modifications: List<String>) {
        saveDelimitedValues("enabled_mods", modifications)
    }

    private fun loadDelimitedValues(key: String): List<String> {
        val raw = preferences.getString(key, "") ?: ""
        return if (raw.isBlank()) emptyList() else raw.split("¦")
    }

    private fun saveDelimitedValues(key: String, values: List<String>) {
        preferences.edit().putString(key, values.joinToString("¦")).apply()
    }
}
