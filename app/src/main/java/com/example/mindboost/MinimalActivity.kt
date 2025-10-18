package com.example.mindboost

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * Minimal activity that will definitely run
 */
class MinimalActivity : AppCompatActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Create a simple TextView programmatically
        val textView = TextView(this).apply {
            text = "🎉 MindBoost App is Working! 🎉\n\nYour app is successfully running!"
            textSize = 18f
            setPadding(32, 32, 32, 32)
        }
        
        setContentView(textView)
    }
}

