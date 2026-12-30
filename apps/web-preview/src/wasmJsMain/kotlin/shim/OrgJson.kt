// The preview keeps its state in memory only, so saving and loading never run; these exist to compile.
package org.json
class JSONException(m: String) : Exception(m)
class JSONObject(s: String? = null) { constructor(m: Map<*, *>) : this(null)
    fun put(k: String, v: Any?) = this; fun has(k: String) = false; fun isNull(k: String) = true; fun keys(): Iterator<String> = emptyList<String>().iterator(); fun length() = 0
    private fun no(): Nothing = throw JSONException("preview")
    fun getInt(k: String): Int = no(); fun getLong(k: String): Long = no(); fun getString(k: String): String = no(); fun getBoolean(k: String): Boolean = no(); fun getDouble(k: String): Double = no(); fun getJSONObject(k: String): JSONObject = no(); fun getJSONArray(k: String): JSONArray = no(); fun get(k: String): Any = no()
    fun optInt(k: String, d: Int = 0) = d; fun optLong(k: String, d: Long = 0) = d; fun optString(k: String, d: String = "") = d; fun optBoolean(k: String, d: Boolean = false) = d; fun optDouble(k: String, d: Double = 0.0) = d; fun optJSONObject(k: String): JSONObject? = null; fun optJSONArray(k: String): JSONArray? = null; fun opt(k: String): Any? = null
    companion object { val NULL = Any() } }
class JSONArray(c: Any? = null) { fun put(v: Any?) = this; fun length() = 0; private fun no(): Nothing = throw JSONException("preview")
    fun getInt(i: Int): Int = no(); fun getLong(i: Int): Long = no(); fun getString(i: Int): String = no(); fun getJSONObject(i: Int): JSONObject = no(); fun getJSONArray(i: Int): JSONArray = no(); fun optString(i: Int, d: String = "") = d; fun optLong(i: Int, d: Long = 0) = d; fun optInt(i: Int, d: Int = 0) = d; fun optJSONObject(i: Int): JSONObject? = null }
