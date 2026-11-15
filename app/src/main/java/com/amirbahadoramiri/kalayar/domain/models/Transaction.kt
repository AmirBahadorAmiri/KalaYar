package com.amirbahadoramiri.kalayar.domain.models

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.Index
import androidx.room.PrimaryKey
import com.aminography.primecalendar.PrimeCalendar
import com.aminography.primecalendar.persian.PersianCalendar
import java.io.Serializable
import java.util.Date


@Entity(
    tableName = "transaction",
    indices = [
        // Sales reports filter by type and time window.
        Index(value = ["transaction_type", "transaction_create_time"]),
        // The transaction list is always sorted newest first. SQLite appends the
        // rowid (transaction_id) to every index entry, so this index also
        // satisfies the "create_time DESC, transaction_id DESC" ordering.
        Index(value = ["transaction_create_time"])
    ]
)
data class Transaction(
    var transaction_type: Byte,
    var transaction_title: String,          // String (32)
    var transaction_create_time: Long,
    var transaction_description: String,    // String (256)

    @PrimaryKey(autoGenerate = true)
    var transaction_id: Long? = null,

) : Serializable {

    @Ignore
    fun getTransactionPersianDate() : String {
        val calendar: PrimeCalendar = PersianCalendar()
        calendar.setTime(Date(transaction_create_time))
        return "${calendar.shortDateString}  ${calendar.hour}:${calendar.minute}:${calendar.second}\n${calendar.weekDayName}"
    }

    @Ignore
    fun getOnlyDate() : String {
        val calendar: PrimeCalendar = PersianCalendar()
        calendar.setTime(Date(transaction_create_time))
        return calendar.shortDateString
    }

    @Ignore
    fun getOnlyTime() : String {
        val calendar: PrimeCalendar = PersianCalendar()
        calendar.setTime(Date(transaction_create_time))
        return String.format("%02d:%02d", calendar.hour, calendar.minute)
    }

    @Ignore
    fun getDayName() : String {
        val calendar: PrimeCalendar = PersianCalendar()
        calendar.setTime(Date(transaction_create_time))
        return calendar.weekDayName
    }

}