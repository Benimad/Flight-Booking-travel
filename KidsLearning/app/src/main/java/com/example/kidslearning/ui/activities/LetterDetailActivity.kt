package com.example.kidslearning.ui.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.kidslearning.R
import com.example.kidslearning.data.models.AlphabetType
import com.example.kidslearning.databinding.ActivityLetterDetailBinding
import com.example.kidslearning.utils.SoundPlayer
import com.example.kidslearning.utils.UISoundType
import com.example.kidslearning.viewmodel.AlphabetViewModel
import com.example.kidslearning.viewmodel.AlphabetViewModelFactory

/**
 * Activity displaying letter details
 */
class LetterDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLetterDetailBinding
    private lateinit var viewModel: AlphabetViewModel
    private lateinit var soundPlayer: SoundPlayer
    private lateinit var alphabetType: AlphabetType
    private var letterId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLetterDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        soundPlayer = SoundPlayer(this)

        // Get data from intent
        letterId = intent.getStringExtra("letterId") ?: ""
        val typeString = intent.getStringExtra("alphabetType") ?: AlphabetType.ARABIC.name
        alphabetType = AlphabetType.valueOf(typeString)

        // Setup toolbar
        setupToolbar()

        // Initialize ViewModel
        val factory = AlphabetViewModelFactory(this)
        viewModel = ViewModelProvider(this, factory)[AlphabetViewModel::class.java]

        // Load letters and find current one
        viewModel.loadLetters(alphabetType)

        // Observe current letter
        observeViewModel()

        // Setup click listeners
        setupClickListeners()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }

    private fun observeViewModel() {
        viewModel.letters.observe(this) { letters ->
            val letter = letters.find { it.id == letterId }
            letter?.let {
                binding.letterText.text = it.character
                binding.exampleText.text = it.example ?: ""
                viewModel.selectLetter(it)
            }
        }
    }

    private fun setupClickListeners() {
        // Play sound button
        binding.playSoundButton.setOnClickListener {
            soundPlayer.playUISound(UISoundType.BUTTON_CLICK)
            viewModel.currentLetter.value?.let { letter ->
                soundPlayer.playSound(letter.soundFile)
            }
        }

        // Trace button
        binding.traceButton.setOnClickListener {
            soundPlayer.playUISound(UISoundType.BUTTON_CLICK)
            val intent = Intent(this, DrawingActivity::class.java)
            intent.putExtra("letterId", letterId)
            intent.putExtra("alphabetType", alphabetType.name)
            startActivity(intent)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        soundPlayer.cleanup()
    }
}
