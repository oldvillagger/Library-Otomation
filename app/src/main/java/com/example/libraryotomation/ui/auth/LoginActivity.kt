package com.example.libraryotomation.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.libraryotomation.R
import com.example.libraryotomation.databinding.ActivityLoginBinding
import com.example.libraryotomation.ui.admin.AdminMainActivity
import com.example.libraryotomation.ui.user.UserMainActivity
import com.example.libraryotomation.utils.SessionManager
import com.example.libraryotomation.viewmodel.UserViewModel
import com.google.android.material.tabs.TabLayout

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: UserViewModel by viewModels()
    private var selectedRole = "admin" // Varsayılan rol

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTabs()
        setupListeners()
        setupObservers()
    }

    private fun setupTabs() {
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText(getString(R.string.admin_girisi)))
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText(getString(R.string.kullanici_girisi)))

        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> {
                        selectedRole = "admin"
                        binding.btnRegister.visibility = View.GONE
                        binding.tilEmail.hint = getString(R.string.kullanici_adi)
                    }
                    1 -> {
                        selectedRole = "user"
                        binding.btnRegister.visibility = View.VISIBLE
                        binding.tilEmail.hint = getString(R.string.eposta)
                    }
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        // İlk başta admin seçili olduğu için Kayıt Ol butonu gizli
        binding.btnRegister.visibility = View.GONE
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            val emailOrName = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (emailOrName.isEmpty()) {
                binding.tilEmail.error = getString(R.string.alan_bos)
                return@setOnClickListener
            } else {
                binding.tilEmail.error = null
            }

            if (password.isEmpty()) {
                binding.tilPassword.error = getString(R.string.alan_bos)
                return@setOnClickListener
            } else {
                binding.tilPassword.error = null
            }

            viewModel.login(emailOrName, password)
        }

        binding.btnRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun setupObservers() {
        viewModel.loginResult.observe(this) { user ->
            if (user != null) {
                if (user.role == selectedRole) {
                    // Oturum açma başarılı
                    SessionManager.saveSession(this, user.id, user.name, user.email, user.role)
                    Toast.makeText(this, getString(R.string.giris_basarili), Toast.LENGTH_SHORT).show()
                    
                    if (user.role == "admin") {
                        startActivity(Intent(this, AdminMainActivity::class.java))
                    } else {
                        startActivity(Intent(this, UserMainActivity::class.java))
                    }
                    finish()
                } else {
                    Toast.makeText(this, "Seçilen rol ile kullanıcı eşleşmedi!", Toast.LENGTH_LONG).show()
                    viewModel.clearLoginResult()
                }
            } else {
                // Eğer loginResult tetiklendiyse ve user null ise şifre/kullanıcı adı hatalıdır
                // Ancak null başlangıç değeri de olabilir, o yüzden tetiklenip tetiklenmediğini ayırt etmek için ViewModel'dan yardım alıyoruz.
            }
        }

        // Giriş başarısız olduğunda kullanıcıyı bilgilendirmek için gözlem
        viewModel.loginResult.observe(this) { user ->
            if (user == null && binding.etEmail.text.toString().isNotEmpty()) {
                Toast.makeText(this, getString(R.string.hatali_giris), Toast.LENGTH_SHORT).show()
            }
        }
    }
}
