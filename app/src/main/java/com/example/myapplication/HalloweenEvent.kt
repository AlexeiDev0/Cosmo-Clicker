package com.example.myapplication

import java.util.Calendar

/** The 2026 event is available through October 31 in the player's local time zone. */
object HalloweenEvent {
    const val DRONE_ID = "drone_42"
    const val SECOND_DRONE_ID = "drone_43"
    val exclusiveDroneIds = setOf(DRONE_ID, SECOND_DRONE_ID)

    fun isActive(now: Long = System.currentTimeMillis(), calendar: Calendar = Calendar.getInstance()): Boolean {
        calendar.timeInMillis = now
        return calendar.get(Calendar.YEAR) == 2026 &&
            calendar.get(Calendar.MONTH) == Calendar.OCTOBER &&
            calendar.get(Calendar.DAY_OF_MONTH) <= 31
    }
}
