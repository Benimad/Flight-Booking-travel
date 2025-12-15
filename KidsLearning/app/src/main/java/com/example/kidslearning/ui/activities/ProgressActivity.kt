package com.example.kidslearning.ui.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.kidslearning.databinding.ActivityProgressBinding

/**
 * Activity displaying user progress and statistics
 */
class ProgressActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProgressBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProgressBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        loadProgress()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }

    private fun loadProgress() {
        // TODO: Load real progress from database
        // For now, set some example data
        binding.totalLettersText.text = "0 / 54"
        binding.arabicLettersText.text = "0 / 28"
        binding.frenchLettersText.text = "0 / 26"

        binding.totalProgressBar.progress = 0
        binding.arabicProgressBar.progress = 0
        binding.frenchProgressBar.progress = 0
    }
}
