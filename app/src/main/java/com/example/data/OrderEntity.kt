package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val orderNo: String,
    val mode: String, // "material" or "lumpsum"
    val customerName: String,
    val phone: String,
    val dateIso: String, // yyyy-MM-dd
    val timeSlot: String, // સવારે, બપોરે, સાંજે
    val eventType: String, // લગ્ન પ્રસંગ, બર્થ ડે પાર્ટી, દાંડિયા રાસ, બર્થ ડે
    val venue: String,
    val flavor: String,
    val guests: Int,
    val rate: Double,
    val workers: Int,
    val machines: Int,
    val vehicleCost: Int,
    val machineCost: Int,
    val opsCost: Int,
    val matCost: Int,
    val revenue: Int,
    val advance: Int,
    val balance: Int,
    val profit: Int,
    val createdAt: Long = System.currentTimeMillis(),
)

data class BizInfo(
    val phone: String = DEFAULT_PHONE,
    val address: String = DEFAULT_ADDRESS,
) {
    companion object {
        const val DEFAULT_PHONE = "દીપકભાઈ: 9426901900 | સુરેશભાઈ: 8401250951 | શ્રવણભાઈ: 97372 23019"
        const val DEFAULT_ADDRESS = "592 ઢૂંઢીયાવાડી, તાજપુરા રોડ, પાલનપુર"
    }
}
