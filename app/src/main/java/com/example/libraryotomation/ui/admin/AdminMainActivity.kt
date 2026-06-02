package com.example.libraryotomation.ui.admin

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.libraryotomation.R
import com.example.libraryotomation.databinding.ActivityAdminMainBinding
import com.example.libraryotomation.ui.auth.LoginActivity
import com.example.libraryotomation.utils.SessionManager

class AdminMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupNavigation()
        if (savedInstanceState == null) {
            // Varsayılan olarak DashboardFragment'i yükle
            loadFragment(DashboardFragment(), "dashboard")
        }
    }

    private fun setupNavigation() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            val fragment = when (item.itemId) {
                R.id.nav_dashboard -> DashboardFragment()
                R.id.nav_books -> BooksFragment()
                R.id.nav_members -> MembersFragment()
                R.id.nav_rentals -> RentalsFragment()
                else -> null
            }
            if (fragment != null) {
                val tag = when (item.itemId) {
                    R.id.nav_dashboard -> "dashboard"
                    R.id.nav_books -> "books"
                    R.id.nav_members -> "members"
                    R.id.nav_rentals -> "rentals"
                    else -> ""
                }
                loadFragment(fragment, tag)
                binding.toolbar.title = "📚 " + item.title
                true
            } else {
                false
            }
        }
    }

    fun selectTab(tabId: Int) {
        binding.bottomNav.selectedItemId = tabId
    }

    private fun loadFragment(fragment: Fragment, tag: String) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment, tag)
            .commit()
    }

    fun logout() {
        SessionManager.clearSession(this)
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
