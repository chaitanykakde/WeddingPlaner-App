package com.chaitany.wedplanworld.utils

import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

object WeddingCountdownHelper {
    
    data class CountdownInfo(
        val days: Long,
        val hours: Long,
        val minutes: Long,
        val seconds: Long,
        val totalDays: Long,
        val isWeddingPassed: Boolean
    )
    
    fun calculateCountdown(weddingDateMillis: Long): CountdownInfo {
        val currentTime = System.currentTimeMillis()
        val timeDifference = weddingDateMillis - currentTime
        
        if (timeDifference <= 0) {
            return CountdownInfo(0, 0, 0, 0, 0, true)
        }
        
        val days = TimeUnit.MILLISECONDS.toDays(timeDifference)
        val hours = TimeUnit.MILLISECONDS.toHours(timeDifference) % 24
        val minutes = TimeUnit.MILLISECONDS.toMinutes(timeDifference) % 60
        val seconds = TimeUnit.MILLISECONDS.toSeconds(timeDifference) % 60
        
        return CountdownInfo(days, hours, minutes, seconds, days, false)
    }
    
    fun formatWeddingDate(dateMillis: Long): String {
        val formatter = SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault())
        return formatter.format(Date(dateMillis))
    }
    
    fun getWeddingPhase(daysRemaining: Long): String {
        return when {
            daysRemaining > 365 -> "Planning Phase"
            daysRemaining > 180 -> "Preparation Phase"
            daysRemaining > 90 -> "Intensive Planning"
            daysRemaining > 30 -> "Final Preparations"
            daysRemaining > 7 -> "Final Week"
            daysRemaining > 0 -> "Wedding Week!"
            else -> "Wedding Day!"
        }
    }
    
    fun getPhaseColor(daysRemaining: Long): String {
        return when {
            daysRemaining > 180 -> "#4CAF50" // Green
            daysRemaining > 90 -> "#FF9800" // Orange
            daysRemaining > 30 -> "#F44336" // Red
            daysRemaining > 7 -> "#9C27B0" // Purple
            else -> "#E91E63" // Pink
        }
    }
    
    fun getTasksForPhase(daysRemaining: Long): List<String> {
        return when {
            daysRemaining > 365 -> listOf(
                "Set wedding date",
                "Create guest list",
                "Set budget",
                "Book venue"
            )
            daysRemaining > 180 -> listOf(
                "Send save the dates",
                "Book photographer",
                "Choose wedding attire",
                "Plan honeymoon"
            )
            daysRemaining > 90 -> listOf(
                "Send invitations",
                "Finalize catering",
                "Book transportation",
                "Plan ceremonies"
            )
            daysRemaining > 30 -> listOf(
                "Confirm RSVPs",
                "Final venue walkthrough",
                "Rehearsal planning",
                "Final fittings"
            )
            daysRemaining > 7 -> listOf(
                "Confirm all vendors",
                "Pack for honeymoon",
                "Prepare emergency kit",
                "Delegate responsibilities"
            )
            else -> listOf(
                "Relax and enjoy!",
                "Get good sleep",
                "Stay hydrated",
                "Trust your planning"
            )
        }
    }
}
