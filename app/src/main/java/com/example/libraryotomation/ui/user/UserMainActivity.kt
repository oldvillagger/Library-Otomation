package com.example.libraryotomation.ui.user

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.libraryotomation.R
import com.example.libraryotomation.databinding.ActivityUserMainBinding
import com.example.libraryotomation.ui.auth.LoginActivity
import com.example.libraryotomation.utils.SessionManager

class UserMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupNavigation()
        if (savedInstanceState == null) {
            // Varsayılan olarak BrowseBooksFragment yükle
            loadFragment(BrowseBooksFragment(), "browse")
        }
    }

    private fun setupNavigation() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_browse_books -> {
                    loadFragment(BrowseBooksFragment(), "browse")
                    binding.toolbar.title = "📚 Kitaplara Göz At"
                    true
                }
                R.id.nav_my_books -> {
                    loadFragment(MyBooksFragment(), "my_books")
                    binding.toolbar.title = "📚 Kiraladıklarım"
                    true
                }
                R.id.nav_logout -> {
                    showLogoutDialog()
                    false // Menü seçim durumunu korumak için false döneriz
                }
                else -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment, tag: String) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment, tag)
            .commit()
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.cikis_yap)
            .setMessage(R.string.cikis_onay)
            .setPositiveButton(R.string.evet) { _, _ ->
                logout()
            }
            .setNegativeButton(R.string.hayir, null)
            .show()
    }

    private fun logout() {
        SessionManager.clearSession(this)
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
