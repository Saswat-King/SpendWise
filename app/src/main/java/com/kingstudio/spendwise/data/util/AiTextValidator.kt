package com.kingstudio.spendwise.data.util

object AiTextValidator {
    private val numberRegex = Regex("""\d+(?:[.,]\d+)*""")

    private fun numbers(text: String): Set<String> =
        numberRegex.findAll(text).map { it.value.replace(",", "") }.toSet()


    fun isValid(source: String, output: String?): Boolean {
        if(output.isNullOrBlank() || output.length !in 20..300) return false
        if(output.contains("http", ignoreCase = true) || output.contains("@")) return false
        return numbers(source) == numbers(output)
    }
}