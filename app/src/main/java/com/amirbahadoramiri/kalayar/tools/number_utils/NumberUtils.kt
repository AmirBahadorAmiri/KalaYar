package com.amirbahadoramiri.kalayar.tools.number_utils

import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Locale

class NumberUtils {

    companion object {

        // Reusing the formatters avoids allocating a new NumberFormat/DecimalFormat
        // for every RecyclerView row bind.
        private val numberFormatter = NumberFormat.getNumberInstance(Locale.US)
        private val decimalFormatter = DecimalFormat("#,###")

        fun numberFormat(value: Int): String {
            return numberFormat(value.toLong())
        }

        fun numberFormat(string: String): String {
            val cleanString = string.replace(",", "")
            return if (cleanString.isEmpty()) "" else numberFormat(cleanString.toLong())
        }

        fun numberFormat(value: Long): String {
            return synchronized(numberFormatter) { numberFormatter.format(value) }
        }

        fun decimalFormat(value: Long): String {
            return synchronized(decimalFormatter) { decimalFormatter.format(value) }
        }

    }

}