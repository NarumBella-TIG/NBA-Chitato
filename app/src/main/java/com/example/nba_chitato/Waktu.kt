package com.example.nba_chitato

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// created_at dari Supabase memakai jam UTC (contoh 2026-12-23T20:04:39), diubah ke jam HP
fun bacaWaktu(createdAt: String?): Date? {
    if (createdAt == null || createdAt.length < 19) return null
    val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
    format.timeZone = TimeZone.getTimeZone("UTC")
    return format.parse(createdAt.substring(0, 19))
}
