package com.example.data.remote

import com.google.api.client.json.gson.GsonFactory
import com.google.api.client.googleapis.auth.oauth2.GoogleCredential
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.services.calendar.Calendar
import com.google.api.services.calendar.model.Event
import com.google.api.services.calendar.model.EventDateTime
import java.util.Date

class CalendarService(private val accessToken: String) {
    private val service: Calendar = Calendar.Builder(
        NetHttpTransport(),
        GsonFactory.getDefaultInstance(),
        null
    ).setHttpRequestInitializer { request ->
        request.headers.authorization = "Bearer $accessToken"
    }.setApplicationName("CampusSync").build()

    fun addEvent(title: String, startTime: Long, endTime: Long) {
        val event = Event().apply {
            summary = title
            start = EventDateTime().setDateTime(com.google.api.client.util.DateTime(Date(startTime)))
            end = EventDateTime().setDateTime(com.google.api.client.util.DateTime(Date(endTime)))
        }
        service.events().insert("primary", event).execute()
    }
}
