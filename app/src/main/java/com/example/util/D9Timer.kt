package com.example.util

import java.time.LocalTime
import java.time.format.DateTimeFormatter

object D9Timer {
    private const val D9_HOUR_MINUTES = 54

    /**
     * Calculates the current D9 time based on a 54-minute harmonic block.
     * Returns a string representing the current harmonic cycle.
     */
    fun getCurrentD9Time(): String {
        val now = LocalTime.now()
        val minutesSinceMidnight = now.hour * 60 + now.minute
        val d9Hour = minutesSinceMidnight / D9_HOUR_MINUTES
        val d9Minute = minutesSinceMidnight % D9_HOUR_MINUTES
        
        return String.format("%02d:%02d D9", d9Hour, d9Minute)
    }

    /**
     * Returns the percentage of the current 54-minute block completed.
     */
    fun getBlockProgress(): Float {
        val now = LocalTime.now()
        val minutesInBlock = now.minute % D9_HOUR_MINUTES
        val secondsInMinute = now.second
        val totalSecondsInBlock = D9_HOUR_MINUTES * 60
        val currentSecondsInBlock = minutesInBlock * 60 + secondsInMinute
        
        // This is a simplification; if we want 54-minute blocks starting from midnight:
        val totalMinutesSinceMidnight = now.hour * 60 + now.minute
        val currentBlockMinute = totalMinutesSinceMidnight % D9_HOUR_MINUTES
        val currentBlockSeconds = currentBlockMinute * 60 + now.second
        
        return currentBlockSeconds.toFloat() / (D9_HOUR_MINUTES * 60)
    }
}
