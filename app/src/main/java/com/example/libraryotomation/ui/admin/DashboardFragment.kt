package com.example.libraryotomation.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.libraryotomation.R
import com.example.libraryotomation.databinding.FragmentDashboardBinding
import com.example.libraryotomation.utils.SessionManager
import com.example.libraryotomation.viewmodel.BookViewModel
import com.example.libraryotomation.viewmodel.RentalViewModel
import com.example.libraryotomation.viewmodel.UserViewModel

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val bookViewModel: BookViewModel by activityViewModels()
    private val userViewModel: UserViewModel by activityViewModels()
    private val rentalViewModel: RentalViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        setupObservers()
    }

    private fun setupUI() {
        val adminName = SessionManager.getUserName(requireContext())
        binding.tvWelcome.text = getString(R.string.iyi_gunler) + ", $adminName! 👋"

        // Hızlı işlemler butonları
        binding.btnQuickAddBook.setOnClickListener {
            (activity as? AdminMainActivity)?.selectTab(R.id.nav_books)
        }

        binding.btnQuickAddMember.setOnClickListener {
            (activity as? AdminMainActivity)?.selectTab(R.id.nav_members)
        }

        binding.btnQuickRent.setOnClickListener {
            (activity as? AdminMainActivity)?.selectTab(R.id.nav_rentals)
        }

        // Çıkış yap butonu
        binding.btnLogout.setOnClickListener {
            androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle(R.string.cikis_yap)
                .setMessage(R.string.cikis_onay)
                .setPositiveButton(R.string.evet) { _, _ ->
                    (activity as? AdminMainActivity)?.logout()
                }
                .setNegativeButton(R.string.hayir, null)
                .show()
        }
    }

    private fun setupObservers() {
        bookViewModel.totalBookCount.observe(viewLifecycleOwner) { count ->
            binding.tvTotalBooks.text = count?.toString() ?: "0"
        }

        userViewModel.memberCount.observe(viewLifecycleOwner) { count ->
            binding.tvTotalMembers.text = count?.toString() ?: "0"
        }

        rentalViewModel.activeRentalCount.observe(viewLifecycleOwner) { count ->
            binding.tvActiveRentals.text = count?.toString() ?: "0"
        }

        rentalViewModel.overdueRentalCount.observe(viewLifecycleOwner) { count ->
            binding.tvOverdueRentals.text = count?.toString() ?: "0"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
