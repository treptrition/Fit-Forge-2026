package com.example

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: "Supplement Reminder"
        val message = intent.getStringExtra("message") ?: "Time to take your scheduled supplement!"
        sendSupplementNotification(context, title, message)
    }
}
