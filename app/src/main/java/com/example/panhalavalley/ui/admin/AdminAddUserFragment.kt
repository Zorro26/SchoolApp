package com.example.panhalavalley.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.panhalavalley.databinding.FragmentAdminAddUserBinding
import com.example.panhalavalley.models.User
import com.example.panhalavalley.viewmodel.AdminViewModel

class AdminAddUserFragment : Fragment() {

    private var _binding: FragmentAdminAddUserBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AdminViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminAddUserBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnAddUser.setOnClickListener {
            validateAndRegister()
        }

        observeViewModel()
    }

    private fun validateAndRegister() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val role = binding.spinnerRole.selectedItem.toString()
        val classId = binding.etClassId.text.toString().trim()

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || classId.isEmpty()) {
            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            Toast.makeText(context, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
            return
        }

        val newUser = User(
            name = name,
            email = email,
            role = role,
            classId = classId
        )

        viewModel.registerUser(newUser, password)
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnAddUser.isEnabled = !isLoading
        }

        viewModel.userCreationStatus.observe(viewLifecycleOwner) { result ->
            when (result) {
                is com.example.panhalavalley.utils.Result.Success -> {
                    Toast.makeText(context, "User Created Successfully", Toast.LENGTH_SHORT).show()
                    clearFields()
                    viewModel.resetStatus()
                }
                is com.example.panhalavalley.utils.Result.Failure -> {
                    Toast.makeText(context, "Error: ${result.exception.message}", Toast.LENGTH_LONG).show()
                    viewModel.resetStatus()
                }
                null -> {}
            }
        }
    }

    private fun clearFields() {
        binding.etName.text?.clear()
        binding.etEmail.text?.clear()
        binding.etPassword.text?.clear()
        binding.etClassId.text?.clear()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
