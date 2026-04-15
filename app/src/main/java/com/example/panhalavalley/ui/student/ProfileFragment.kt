package com.example.panhalavalley.ui.student

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.example.panhalavalley.R
import com.example.panhalavalley.databinding.FragmentProfileBinding
import com.example.panhalavalley.ui.auth.LoginActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.example.panhalavalley.models.User
import com.example.panhalavalley.viewmodel.ProfileViewModel

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val viewModel: ProfileViewModel by viewModels()

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            auth.currentUser?.uid?.let { uid ->
                viewModel.uploadProfileImage(uid, it)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        fetchUserProfile()
        observeViewModel()

        binding.ivProfile.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        binding.btnLogout.setOnClickListener {
            auth.signOut()
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    private fun observeViewModel() {
        viewModel.uploadStatus.observe(viewLifecycleOwner) { result ->
            when (result) {
                is com.example.panhalavalley.utils.Result.Success -> {
                    Glide.with(this).load(result.data).into(binding.ivProfile)
                    Toast.makeText(context, "Profile updated", Toast.LENGTH_SHORT).show()
                    viewModel.resetStatus()
                }
                is com.example.panhalavalley.utils.Result.Failure -> {
                    Toast.makeText(context, "Upload failed: ${result.exception.message}", Toast.LENGTH_SHORT).show()
                }
                null -> {}
            }
        }
    }

    private fun fetchUserProfile() {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).get()
            .addOnSuccessListener { document ->
                val user = document.toObject(User::class.java)
                user?.let {
                    binding.tvProfileName.text = it.name
                    binding.tvProfileEmail.text = it.email
                    binding.tvProfileRole.text = "${it.role}${if (it.classId.isNotEmpty()) " | " + it.classId else ""}"
                    
                    if (it.profileImageUrl.isNotEmpty()) {
                        Glide.with(this)
                            .load(it.profileImageUrl)
                            .placeholder(android.R.drawable.ic_menu_gallery)
                            .into(binding.ivProfile)
                    }
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
