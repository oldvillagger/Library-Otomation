package com.example.libraryotomation.ui.admin

import android.app.Dialog
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import com.example.libraryotomation.R
import com.example.libraryotomation.data.model.User
import com.example.libraryotomation.databinding.DialogAddEditMemberBinding
import com.example.libraryotomation.utils.HashUtils
import com.example.libraryotomation.viewmodel.UserViewModel

class AddEditMemberDialog : DialogFragment() {

    private var _binding: DialogAddEditMemberBinding? = null
    private val binding get() = _binding!!

    private val viewModel: UserViewModel by activityViewModels()
    private var memberId: Int = -1

    companion object {
        private const val ARG_MEMBER_ID = "member_id"

        fun newInstance(memberId: Int = -1): AddEditMemberDialog {
            val fragment = AddEditMemberDialog()
            val args = Bundle()
            args.putInt(ARG_MEMBER_ID, memberId)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        memberId = arguments?.getInt(ARG_MEMBER_ID, -1) ?: -1
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogAddEditMemberBinding.inflate(layoutInflater)

        val builder = AlertDialog.Builder(requireContext())
            .setView(binding.root)
            .setTitle(if (memberId == -1) R.string.uye_ekle else R.string.uye_duzenle)
            .setPositiveButton(R.string.kaydet, null)
            .setNegativeButton(R.string.iptal, null)

        val dialog = builder.create()

        if (memberId != -1) {
            binding.tvPasswordHint.visibility = View.VISIBLE
            binding.tilPassword.hint = "Şifre (Değiştirmek istemiyorsanız boş bırakın)"
            loadMemberData()
        }

        return dialog
    }

    private fun loadMemberData() {
        val member = viewModel.allMembers.value?.find { it.id == memberId }
        if (member != null) {
            binding.etName.setText(member.name)
            binding.etEmail.setText(member.email)
            binding.etPhone.setText(member.phone)
            binding.etNationalId.setText(member.nationalId)
        }
    }

    override fun onResume() {
        super.onResume()
        val dialog = dialog as? AlertDialog
        val positiveButton = dialog?.getButton(AlertDialog.BUTTON_POSITIVE)
        positiveButton?.setOnClickListener {
            if (saveMember()) {
                dismiss()
            }
        }
    }

    private fun saveMember(): Boolean {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val nationalId = binding.etNationalId.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (name.isEmpty()) {
            binding.tilName.error = getString(R.string.alan_bos)
            return false
        } else binding.tilName.error = null

        if (email.isEmpty()) {
            binding.tilEmail.error = getString(R.string.alan_bos)
            return false
        } else binding.tilEmail.error = null

        // Email format check
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Geçersiz e-posta formatı!"
            return false
        } else binding.tilEmail.error = null

        val oldMember = viewModel.allMembers.value?.find { it.id == memberId }

        // Şifre kontrolü
        val passwordHash = if (memberId == -1) {
            if (password.isEmpty()) {
                binding.tilPassword.error = getString(R.string.alan_bos)
                return false
            }
            HashUtils.hash(password)
        } else {
            if (password.isEmpty()) {
                oldMember?.passwordHash ?: ""
            } else {
                HashUtils.hash(password)
            }
        }

        val member = User(
            id = if (memberId == -1) 0 else memberId,
            name = name,
            email = email,
            phone = phone,
            nationalId = nationalId,
            passwordHash = passwordHash,
            role = "user",
            registrationDate = oldMember?.registrationDate ?: System.currentTimeMillis()
        )

        if (memberId == -1) {
            // E-posta benzersizlik kontrolü
            val emailExists = viewModel.allMembers.value?.any { it.email.equals(email, ignoreCase = true) } ?: false
            if (emailExists) {
                binding.tilEmail.error = getString(R.string.eposta_kayitli)
                return false
            }
            viewModel.insertMember(member)
            Toast.makeText(requireContext(), R.string.uye_eklendi, Toast.LENGTH_SHORT).show()
        } else {
            // E-posta çakışma kontrolü
            val emailConflict = viewModel.allMembers.value?.any { it.id != memberId && it.email.equals(email, ignoreCase = true) } ?: false
            if (emailConflict) {
                binding.tilEmail.error = getString(R.string.eposta_kayitli)
                return false
            }
            viewModel.updateMember(member)
            Toast.makeText(requireContext(), R.string.uye_guncellendi, Toast.LENGTH_SHORT).show()
        }

        return true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
