package com.project.coffeediseasedetectapp

import android.app.Application
import androidx.emoji2.text.EmojiCompat
import androidx.emoji2.text.DefaultEmojiCompatConfig

class CoffeeDiseaseApp : Application() {
    override fun onCreate() {
        super.onCreate()
        initEmojiCompat()
    }

    private fun initEmojiCompat() {
        val config = DefaultEmojiCompatConfig.create(applicationContext)
        if (config != null) {
            config.setReplaceAll(true)
            EmojiCompat.init(config)
        }
    }
}