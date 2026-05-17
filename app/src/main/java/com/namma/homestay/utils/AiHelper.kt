package com.namma.homestay.utils

object AiHelper {
    fun buildMenuDescription(breakfast: String, lunch: String, dinner: String, special: String): String {
        val featured = listOf(breakfast, lunch, dinner, special).filter { it.isNotBlank() }.joinToString(", ")
        return if (featured.isBlank()) {
            "Fresh home-style meals prepared with local ingredients."
        } else {
            "Today we are serving $featured, made with local flavors and homely care."
        }
    }

    fun translateKannadaEnglish(text: String): String {
        val words = mapOf(
            "akki rotti" to "rice flatbread",
            "neer dosa" to "soft coastal dosa",
            "fish curry" to "meenina saaru",
            "bamboo shoot curry" to "kanile palya",
            "breakfast" to "belagina tindi",
            "lunch" to "madhyahna oota",
            "dinner" to "ratri oota"
        )
        var translated = text
        words.forEach { (source, target) ->
            translated = translated.replace(source, target, ignoreCase = true)
        }
        return translated
    }
}
