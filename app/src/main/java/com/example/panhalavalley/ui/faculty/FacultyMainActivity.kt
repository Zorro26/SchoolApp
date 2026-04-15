package com.example.panhalavalley.ui.faculty

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.panhalavalley.R
import com.example.panhalavalley.databinding.ActivityFacultyMainBinding

class FacultyMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFacultyMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFacultyMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment_faculty) as NavHostFragment
        val navController = navHostFragment.navController
        binding.bottomNavFaculty.setupWithNavController(navController)
    }
}
