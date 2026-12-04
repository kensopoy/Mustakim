package com.haydinamaza.app.data.quranaudio

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RecitersResponse(
    val reciters: List<ReciterDto> = emptyList()
)

@Serializable
data class ReciterDto(
    val id: Int,
    val name: String,
    val letter: String = "",
    val moshaf: List<MoshafDto> = emptyList()
)

@Serializable
data class MoshafDto(
    val id: Int,
    val name: String,
    val server: String,
    @SerialName("surah_total") val surahTotal: Int = 0,
    @SerialName("surah_list") val surahList: String = ""
)

@Serializable
data class SuwarResponse(
    val suwar: List<SurahDto> = emptyList()
)

@Serializable
data class SurahDto(
    val id: Int,
    val name: String,
    @SerialName("start_page") val startPage: Int = 0,
    @SerialName("end_page") val endPage: Int = 0,
    val makkia: Int = 0,
    val type: Int = 0
)

data class Reciter(
    val id: Int,
    val name: String,
    val letter: String,
    val moshafs: List<Moshaf>
)

data class Moshaf(
    val id: Int,
    val name: String,
    val server: String,
    val surahTotal: Int,
    val surahIds: List<Int>
)

data class SurahItem(
    val id: Int,
    val name: String
)

fun ReciterDto.toDomain() = Reciter(
    id = id,
    name = name,
    letter = letter,
    moshafs = moshaf.map { it.toDomain() }
)

fun MoshafDto.toDomain() = Moshaf(
    id = id,
    name = name,
    server = server,
    surahTotal = surahTotal,
    surahIds = surahList.split(",")
        .mapNotNull { it.trim().toIntOrNull() }
        .filter { it in 1..114 }
)

fun SurahDto.toDomain() = SurahItem(id = id, name = name)
