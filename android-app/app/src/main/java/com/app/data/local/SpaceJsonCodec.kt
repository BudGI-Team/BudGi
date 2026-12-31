package com.app.data.local

import org.json.JSONArray
import org.json.JSONObject

/**
 * Reflection-free, R8/ProGuard-safe JSON codec for SharedSpace JSON blobs.
 * Eliminates anonymous Gson TypeToken crashes under AGP 9 R8 full mode.
 */
object SpaceJsonCodec {

    fun parseList(json: String?): List<Map<String, Any>> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(json)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    add(jsonObjectToMap(obj))
                }
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun encodeList(list: List<Map<String, Any?>>): String {
        return try {
            val array = JSONArray()
            list.forEach { item ->
                array.put(mapToJsonObject(item))
            }
            array.toString()
        } catch (_: Throwable) {
            "[]"
        }
    }

    private fun jsonObjectToMap(obj: JSONObject): Map<String, Any> {
        val result = LinkedHashMap<String, Any>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val value = obj.opt(key)
            val converted = convertFromJson(value)
            if (converted != null) {
                result[key] = converted
            }
        }
        return result
    }

    private fun convertFromJson(value: Any?): Any? = when (value) {
        null, JSONObject.NULL -> null
        is JSONObject -> jsonObjectToMap(value)
        is JSONArray -> buildList(value.length()) {
            for (i in 0 until value.length()) {
                convertFromJson(value.opt(i))?.let { add(it) }
            }
        }
        else -> value
    }

    private fun mapToJsonObject(map: Map<*, *>): JSONObject {
        val obj = JSONObject()
        map.forEach { (k, v) ->
            if (k is String) {
                obj.put(k, convertToJson(v))
            }
        }
        return obj
    }

    private fun convertToJson(value: Any?): Any? = when (value) {
        null -> JSONObject.NULL
        is Map<*, *> -> mapToJsonObject(value)
        is Collection<*> -> JSONArray().apply {
            value.forEach { put(convertToJson(it)) }
        }
        is Array<*> -> JSONArray().apply {
            value.forEach { put(convertToJson(it)) }
        }
        else -> value
    }
}
