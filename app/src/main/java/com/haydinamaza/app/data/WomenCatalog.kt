package com.haydinamaza.app.data

import android.content.Context
import org.json.JSONArray

data class WomenAdviceItem(
    val id: String,
    val title: String,
    val ayetHadis: String,
    val aciklama: String,
    val kaynak: String
)

data class WomenCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val items: List<WomenAdviceItem>
)

object WomenCatalog {
    @Volatile
    private var cached: List<WomenCategory>? = null

    fun loadCategories(context: Context): List<WomenCategory> {
        cached?.let { return it }
        val loaded = runCatching {
            val raw = context.assets.open("women_catalog.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            val arr = JSONArray(raw)
            buildList<WomenCategory> {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val itemsArr = obj.getJSONArray("items")
                    val itemsList = buildList<WomenAdviceItem> {
                        for (j in 0 until itemsArr.length()) {
                            val itObj = itemsArr.getJSONObject(j)
                            add(
                                WomenAdviceItem(
                                    id = itObj.optString("id"),
                                    title = itObj.optString("title"),
                                    ayetHadis = itObj.optString("ayetHadis"),
                                    aciklama = itObj.optString("aciklama"),
                                    kaynak = itObj.optString("kaynak")
                                )
                            )
                        }
                    }
                    add(
                        WomenCategory(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            subtitle = obj.optString("subtitle"),
                            items = itemsList
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
        cached = loaded
        return loaded
    }
}
