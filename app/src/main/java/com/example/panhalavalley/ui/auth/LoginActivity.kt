package com.example.panhalavalley.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.panhalavalley.databinding.ActivityLoginBinding
import com.example.panhalavalley.models.User
import com.example.panhalavalley.ui.admin.AdminMainActivity
import com.example.panhalavalley.ui.faculty.FacultyMainActivity
import com.example.panhalavalley.ui.student.StudentMainActivity
import com.example.panhalavalley.viewmodel.AuthViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Check for existing session
        viewModel.checkUserSession()

        // Observe logged-in user
        viewModel.currentUser.observe(this) { user ->
            if (user != null) {
                redirectUser(user)
            }
        }

        // Observe login result
        viewModel.loginStatus.observe(this) { result ->
            binding.progressBar.visibility = View.GONE
            binding.btnLogin.isEnabled = true

            when (result) {
                is com.example.panhalavalley.utils.Result.Success -> {
                    val user = result.data
                    if (user != null) {
                        redirectUser(user)
                    } else {
                        Toast.makeText(this, "User not found in database", Toast.LENGTH_SHORT).show()
                    }
                }

                is com.example.panhalavalley.utils.Result.Failure -> {
                    Toast.makeText(
                        this,
                        "Login failed: ${result.exception.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        // Login button
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.progressBar.visibility = View.VISIBLE
            binding.btnLogin.isEnabled = false
            viewModel.login(email, password)
        }
    }

    // ✅ Redirect based on role (FIXED)
    private fun redirectUser(user: User) {

        updateFCMToken() // 🔥 Important

        // 🔥 FIX: handle case + spaces safely
        val role = user.role?.trim()?.lowercase()

        val intent = when (role) {
            "student" -> Intent(this, StudentMainActivity::class.java)
            "faculty" -> Intent(this, FacultyMainActivity::class.java)
            "admin" -> Intent(this, AdminMainActivity::class.java)
            else -> null
        }

        if (intent != null) {
            startActivity(intent)
            finish()
        } else {
            Toast.makeText(this, "Invalid role assignment: $role", Toast.LENGTH_SHORT).show()
        }
    }

    // ✅ FCM Token update function
    private fun updateFCMToken() {
        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val token = task.result
                    val uid = FirebaseAuth.getInstance().currentUser?.uid

                    if (uid != null) {
                        FirebaseFirestore.getInstance()
                            .collection("users")
                            .document(uid)
                            .update("fcmToken", token)
                    }
                }
            }
    }
}
