package ander.somnus.wear.data

data class UserSettings(
    val targetTimeMillis: Long,

    val windowMinutes: Int,

    val isAlarmEnabled: Boolean
)