// MainActivity - Activité principale avec 4 onglets
package com.sleep_tracker.app.activities

import android.os.Bundle
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.sleep_tracker.app.R
import com.sleep_tracker.app.databinding.ActivityMainBinding
import com.sleep_tracker.app.ui.adapters.MainPagerAdapter
import com.sleep_tracker.app.utils.WorkManagerHelper

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var workManagerHelper: WorkManagerHelper
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        workManagerHelper = WorkManagerHelper(this)
        setupViewPager()
        setupTabLayout()
        initializeWorkManager()
    }
    
    private fun setupViewPager() {
        val adapter = MainPagerAdapter(this)
        binding.viewPagerMain.adapter = adapter
        
        // Prévenir la modification par balayage entre onglets si nécessaire
        binding.viewPagerMain.isUserInputEnabled = false
    }
    
    private fun setupTabLayout() {
        TabLayoutMediator(binding.tabLayoutMain, binding.viewPagerMain) { tab, position ->
            when (position) {
                0 -> {
                    tab.text = getString(R.string.tab_dashboard)
                    tab.icon = getDrawable(R.drawable.ic_tab_dashboard)
                }
                1 -> {
                    tab.text = getString(R.string.tab_goals)
                    tab.icon = getDrawable(R.drawable.ic_tab_goals)
                }
                2 -> {
                    tab.text = getString(R.string.tab_tips)
                    tab.icon = getDrawable(R.drawable.ic_tab_tips)
                }
                3 -> {
                    tab.text = getString(R.string.tab_account)
                    tab.icon = getDrawable(R.drawable.ic_tab_account)
                }
            }
        }.attach()
        
        // Gestion des clics sur les onglets
        binding.tabLayoutMain.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                // Actions lors de la sélection d'un onglet
            }
            
            override fun onTabUnselected(tab: TabLayout.Tab?) {
                // Actions lors de la désélection d'un onglet
            }
            
            override fun onTabReselected(tab: TabLayout.Tab?) {
                // Actions lors de la resélection d'un onglet
            }
        })
    }
    
    private fun initializeWorkManager() {
        workManagerHelper.scheduleDailyReminders()
    }
    
    override fun onBackPressed() {
        // Empêcher le retour à l'écran de splash
        if (binding.viewPagerMain.currentItem == 0) {
            // Sur l'onglet dashboard, fermer l'application
            finishAffinity()
        } else {
            // Sinon, retourner au premier onglet
            binding.viewPagerMain.currentItem = 0
        }
    }
}