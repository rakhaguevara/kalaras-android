package com.example.smartcalendar.core.testing

import com.example.smartcalendar.data.JamDemo
import com.example.smartcalendar.data.RepositoriDemo
import com.example.smartcalendar.data.ai.LayananAiDemo
import com.example.smartcalendar.data.demo.AiTersimpan

/** A fresh demo world for one test. */
class LingkunganDemo {
    val jam = JamDemo()
    val repo = RepositoriDemo(jam)
    private val tersimpan = AiTersimpan(jam.awalMinggu, jam.zona)
    val ai = LayananAiDemo { tersimpan }
}
