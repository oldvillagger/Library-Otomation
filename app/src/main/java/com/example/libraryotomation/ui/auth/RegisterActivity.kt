package com.example.libraryotomation.ui.auth

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.libraryotomation.R
import com.example.libraryotomation.databinding.ActivityRegisterBinding
import com.example.libraryotomation.viewmodel.UserViewModel

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: UserViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        setupObservers()
    }

    private fun setupListeners() {
        binding.btnRegister.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val nationalId = binding.etNationalId.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val passwordConfirm = binding.etPasswordConfirm.text.toString().trim()

            if (name.isEmpty()) {
                binding.tilName.error = getString(R.string.alan_bos)
                return@setOnClickListener
            } else binding.tilName.error = null

            if (email.isEmpty()) {
                binding.tilEmail.error = getString(R.string.alan_bos)
                return@setOnClickListener
            } else binding.tilEmail.error = null

            if (password.isEmpty()) {
                binding.tilPassword.error = getString(R.string.alan_bos)
                return@setOnClickListener
            } else binding.tilPassword.error = null

            if (password != passwordConfirm) {
                binding.tilPasswordConfirm.error = getString(R.string.sifreler_eslesmiyor)
                return@setOnClickListener
            } else binding.tilPasswordConfirm.error = null

            viewModel.register(name, email, phone, nationalId, password)
        }

        binding.btnLogin.setOnClickListener {
            finish()
        }
    }

    private fun setupObservers() {
        viewModel.registerResult.observe(this) { success ->
            if (success) {
                Toast.makeText(this, getString(R.string.kayit_basarili), Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        viewModel.errorMessage.observe(this) { message ->
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }
    }
}
