package com.example.kidslearning

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.kidslearning.ui.activities.SplashActivity

/**
 * Main Activity - Redirects to Splash Screen
 */
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Redirect to splash screen
        startActivity(Intent(this, SplashActivity::class.java))
        finish()
    }
}
