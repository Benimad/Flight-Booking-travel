package com.example.kidslearning.ui.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import com.example.kidslearning.R
import com.example.kidslearning.data.models.AlphabetType
import com.example.kidslearning.databinding.ActivityAlphabetGridBinding
import com.example.kidslearning.ui.adapters.LetterAdapter
import com.example.kidslearning.viewmodel.AlphabetViewModel
import com.example.kidslearning.viewmodel.AlphabetViewModelFactory

/**
 * Activity displaying grid of letters
 */
class AlphabetGridActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAlphabetGridBinding
    private lateinit var viewModel: AlphabetViewModel
    private lateinit var adapter: LetterAdapter
    private lateinit var alphabetType: AlphabetType

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAlphabetGridBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get alphabet type from intent
        val typeString = intent.getStringExtra("alphabetType") ?: AlphabetType.ARABIC.name
        alphabetType = AlphabetType.valueOf(typeString)

        // Setup toolbar
        setupToolbar()

        // Initialize ViewModel
        val factory = AlphabetViewModelFactory(this)
        viewModel = ViewModelProvider(this, factory)[AlphabetViewModel::class.java]

        // Setup RecyclerView
        setupRecyclerView()

        // Load letters
        viewModel.loadLetters(alphabetType)

        // Observe data
        observeViewModel()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val title = when (alphabetType) {
            AlphabetType.ARABIC -> "Alphabet Arabe"
            AlphabetType.FRENCH -> "Alphabet Français"
        }
        binding.toolbar.title = title

        // Set toolbar color
        val color = when (alphabetType) {
            AlphabetType.ARABIC -> getColor(R.color.primary_orange)
            AlphabetType.FRENCH -> getColor(R.color.primary_purple)
        }
        binding.toolbar.setBackgroundColor(color)

        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }

    private fun setupRecyclerView() {
        adapter = LetterAdapter { letter ->
            val intent = Intent(this, LetterDetailActivity::class.java)
            intent.putExtra("letterId", letter.id)
            intent.putExtra("alphabetType", alphabetType.name)
            startActivity(intent)
        }

        binding.lettersRecyclerView.apply {
            layoutManager = GridLayoutManager(this@AlphabetGridActivity, 4)
            this.adapter = this@AlphabetGridActivity.adapter
        }
    }

    private fun observeViewModel() {
        // Observe loading state
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        // Observe letters
        viewModel.letters.observe(this) { letters ->
            adapter.submitList(letters)
        }
    }
}
