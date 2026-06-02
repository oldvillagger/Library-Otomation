package com.example.libraryotomation.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.libraryotomation.R
import com.example.libraryotomation.adapter.RentalAdapter
import com.example.libraryotomation.data.model.RentalWithDetails
import com.example.libraryotomation.databinding.FragmentRentalsBinding
import com.example.libraryotomation.viewmodel.BookViewModel
import com.example.libraryotomation.viewmodel.RentalViewModel

class RentalsFragment : Fragment() {

    private var _binding: FragmentRentalsBinding? = null
    private val binding get() = _binding!!

    private val rentalViewModel: RentalViewModel by activityViewModels()
    private val bookViewModel: BookViewModel by activityViewModels()
    private lateinit var adapter: RentalAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRentalsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupFilters()
        setupListeners()
        setupObservers()
    }

    private fun setupRecyclerView() {
        adapter = RentalAdapter(
            onReturn = { rentalWithDetails ->
                showReturnConfirmDialog(rentalWithDetails)
            },
            onDelete = { rentalWithDetails ->
                showDeleteConfirmDialog(rentalWithDetails)
            }
        )
        binding.recyclerRentals.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerRentals.adapter = adapter
    }

    private fun setupFilters() {
        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            val filter = when (checkedIds.firstOrNull()) {
                R.id.chipActive -> "active"
                R.id.chipOverdue -> "overdue"
                R.id.chipReturned -> "returned"
                else -> ""
            }
            rentalViewModel.setStatusFilter(filter)
        }
    }

    private fun setupListeners() {
        binding.fabNewRental.setOnClickListener {
            NewRentalDialog().show(childFragmentManager, "new_rental")
        }
    }

    private fun setupObservers() {
        // Filtrelenmiş kiralamaları dinle
        rentalViewModel.filteredRentals.observe(viewLifecycleOwner) { rentals ->
            adapter.submitList(rentals)
            binding.tvRentalCount.text = "${rentals.size} kiralama"
            if (rentals.isEmpty()) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.recyclerRentals.visibility = View.GONE
            } else {
                binding.tvEmpty.visibility = View.GONE
                binding.recyclerRentals.visibility = View.VISIBLE
            }
        }

        // RentalViewModel'dan gelen işlem başarı mesajlarını izle
        rentalViewModel.operationResult.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                rentalViewModel.clearOperationResult()
            }
        }
    }

    private fun showReturnConfirmDialog(item: RentalWithDetails) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.kitap_iade)
            .setMessage("Bu kitabı iade almak istediğinize emin misiniz?")
            .setPositiveButton(R.string.iade_et) { _, _ ->
                rentalViewModel.returnBook(item.rental)
                bookViewModel.increaseCopies(item.rental.bookId)
            }
            .setNegativeButton(R.string.iptal, null)
            .show()
    }

    private fun showDeleteConfirmDialog(item: RentalWithDetails) {
        AlertDialog.Builder(requireContext())
            .setTitle("Kiralama Kaydını Sil")
            .setMessage(R.string.kiralama_sil_onay)
            .setPositiveButton(R.string.sil) { _, _ ->
                rentalViewModel.deleteRental(item.rental)
                // Eğer kitap henüz iade edilmemişse, kaydı silerken kopyayı geri iade etmeliyiz
                if (item.rental.status == "active" || item.rental.status == "overdue") {
                    bookViewModel.increaseCopies(item.rental.bookId)
                }
                Toast.makeText(requireContext(), "Kiralama kaydı silindi.", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.iptal, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
