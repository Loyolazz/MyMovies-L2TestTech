package com.example.mymovies.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import java.time.Duration
import java.time.Instant

class CalendarScheduler(private val context: Context) {

    data class CalendarEvent(
        val title: String,
        val description: String,
        val start: Instant
    )

    fun open(event: CalendarEvent): Boolean {
        val end = event.start.plus(Duration.ofHours(DEFAULT_DURATION_HOURS))
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, event.title)
            putExtra(CalendarContract.Events.DESCRIPTION, event.description)
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, event.start.toEpochMilli())
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, end.toEpochMilli())
            putExtra(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_BUSY)
        }

        return try {
            context.startActivity(intent)
            true
        } catch (error: ActivityNotFoundException) {
            false
        }
    }

    fun remove(event: CalendarEvent): Boolean {
        val end = event.start.plus(Duration.ofHours(DEFAULT_DURATION_HOURS))
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = CalendarContract.CONTENT_URI.buildUpon()
                .appendPath("time")
                .build()
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, event.start.toEpochMilli())
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, end.toEpochMilli())
            putExtra(CalendarContract.Events.TITLE, event.title)
            putExtra(CalendarContract.Events.DESCRIPTION, event.description)
        }

        return try {
            context.startActivity(intent)
            true
        } catch (error: ActivityNotFoundException) {
            false
        }
    }

    companion object {
        private const val DEFAULT_DURATION_HOURS = 2L
    }
}
