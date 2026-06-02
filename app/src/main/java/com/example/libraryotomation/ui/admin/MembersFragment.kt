package com.example.libraryotomation.ui.admin

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.libraryotomation.R
import com.example.libraryotomation.adapter.MemberAdapter
import com.example.libraryotomation.data.model.User
import com.example.libraryotomation.databinding.FragmentMembersBinding
import com.example.libraryotomation.viewmodel.UserViewModel

class MembersFragment : Fragment() {

    private var _binding: FragmentMembersBinding? = null
    private val binding get() = _binding!!

    private val viewModel: UserViewModel by activityViewModels()
    private lateinit var adapter: MemberAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMembersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearch()
        setupListeners()
        setupObservers()
    }

    private fun setupRecyclerView() {
        adapter = MemberAdapter(
            onEdit = { member ->
                AddEditMemberDialog.newInstance(member.id).show(childFragmentManager, "edit_member")
            },
            onDelete = { member ->
                showDeleteConfirmDialog(member)
            }
        )
        binding.recyclerMembers.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerMembers.adapter = adapter
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.setSearchQuery(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupListeners() {
        binding.fabAddMember.setOnClickListener {
            AddEditMemberDialog.newInstance().show(childFragmentManager, "add_member")
        }
    }

    private fun setupObservers() {
        viewModel.filteredMembers.observe(viewLifecycleOwner) { members ->
            // Sadece user rolündekileri listele (admin listede gözükmesin)
            val filteredList = members.filter { it.role == "user" }
            adapter.submitList(filteredList)
            binding.tvMemberCount.text = "${filteredList.size} üye"
            if (filteredList.isEmpty()) {
                binding.tvEmpty.visibility = View.VISIBLE
                binding.recyclerMembers.visibility = View.GONE
            } else {
                binding.tvEmpty.visibility = View.GONE
                binding.recyclerMembers.visibility = View.VISIBLE
            }
        }
    }

    private fun showDeleteConfirmDialog(member: User) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.uye_sil)
            .setMessage(R.string.uye_sil_onay)
            .setPositiveButton(R.string.sil) { _, _ ->
                viewModel.deleteMember(member)
            }
            .setNegativeButton(R.string.iptal, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
