package com.chaitany.wedplanworld.features.guests

data class Guest(
    val id: String = "",
    val name: String = "",
    val status: RSVPStatus = RSVPStatus.INVITED,
    val email: String = "",
    val phone: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

enum class RSVPStatus {
    INVITED, ATTENDING, DECLINED
}
