package com.example.libraryotomation.ui.user

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.libraryotomation.adapter.RentalAdapter
import com.example.libraryotomation.databinding.FragmentMyBooksBinding
import com.example.libraryotomation.utils.SessionManager
import com.example.libraryotomation.viewmodel.RentalViewModel

class MyBooksFragment : Fragment() {

    private var _binding: FragmentMyBooksBinding? = null
    private val binding get() = _binding!!

    private val rentalViewModel: RentalViewModel by activityViewModels()
    private lateinit var adapter: RentalAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyBooksBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupObservers()
    }

    private fun setupRecyclerView() {
        // Kullanıcı kendi kiralama geçmişini görüntülerken silme ve iade etme butonları gizlenir
        adapter = RentalAdapter(
            onReturn = {},
            onDelete = {},
            showActions = false
        )
        binding.recyclerMyBooks.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerMyBooks.adapter = adapter
    }

    private fun setupObservers() {
        val userId = SessionManager.getUserId(requireContext())
        if (userId != -1) {
            rentalViewModel.getRentalsByUser(userId).observe(viewLifecycleOwner) { rentals ->
                adapter.submitList(rentals)
                if (rentals.isEmpty()) {
                    binding.layoutEmpty.visibility = View.VISIBLE
                    binding.recyclerMyBooks.visibility = View.GONE
                } else {
                    binding.layoutEmpty.visibility = View.GONE
                    binding.recyclerMyBooks.visibility = View.VISIBLE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
