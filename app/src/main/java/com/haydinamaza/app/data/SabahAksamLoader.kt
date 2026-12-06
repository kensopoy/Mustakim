package com.haydinamaza.app.data

import android.content.Context
import com.haydinamaza.app.model.ZikirItem
import org.json.JSONObject

object SabahAksamLoader {
    fun loadCategory(
        context: Context,
        assetName: String,
        catId: String,
        catTitle: String,
        arabicTitle: String
    ): ZikirCategory {
        val raw = runCatching {
            context.assets.open(assetName).bufferedReader().use { it.readText() }
        }.getOrNull() ?: return ZikirCategory(catId, catTitle, arabicTitle, emptyList())

        val root = JSONObject(raw)
        val arr = root.optJSONArray("zikirler") ?: return ZikirCategory(catId, catTitle, arabicTitle, emptyList())
        val list = ArrayList<ZikirItem>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val idNum = o.optInt("id", i + 1)
            val rawBaslik = o.optString("baslik", "").trim()
            val baslik = if (rawBaslik.isBlank() || rawBaslik == "null") "Zikir $idNum" else rawBaslik
            val sayfa = o.optString("sayfa", "").trim()
            val tekrar = o.optInt("tekrar", 1).coerceAtLeast(1)
            val tekrarNotu = o.optString("tekrar_notu", "").trim()
            val arapca = o.optString("arapca", "").trim()
                .replace(" \u06dd ", " ﴿•﴾ ")
                .replace("\u06dd", " ﴿•﴾ ")
            val turkce = o.optString("turkce", "").trim()

            val dipArr = o.optJSONArray("dipnotlar")
            val dipNotes = mutableListOf<String>()
            if (dipArr != null) {
                for (j in 0 until dipArr.length()) {
                    val dObj = dipArr.optJSONObject(j) ?: continue
                    val metin = dObj.optString("metin", "").trim()
                    if (metin.isNotBlank() && metin != "null") {
                        dipNotes.add(metin)
                    }
                }
            }
            val src = buildString {
                if (sayfa.isNotBlank()) append("s. $sayfa")
                if (tekrarNotu.isNotBlank()) {
                    if (isNotEmpty()) append(" • ")
                    append(tekrarNotu)
                }
                if (dipNotes.isNotEmpty()) {
                    if (isNotEmpty()) append(" • ")
                    append(dipNotes.joinToString(" "))
                }
            }.ifBlank { catTitle }

            list.add(
                ZikirItem(
                    id = "${catId}_$idNum",
                    title = baslik,
                    arabicText = arapca,
                    transliteration = "",
                    turkishMeaning = turkce,
                    targetCount = tekrar,
                    sourceCitation = src
                )
            )
        }
        return ZikirCategory(catId, catTitle, arabicTitle, list)
    }
}
