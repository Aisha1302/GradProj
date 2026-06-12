package com.example.fuelify.dialogs

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import com.example.fuelify.R
import com.example.fuelify.auth.network.SessionManager
import com.example.fuelify.data.models.ConvertGuestRequest
import com.example.fuelify.data.api.RetrofitClient
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GuestConvertDialog : BottomSheetDialogFragment() {

    private lateinit var tilFirstName: TextInputLayout
    private lateinit var tilLastName: TextInputLayout
    private lateinit var tilUsername: TextInputLayout
    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilPassword: TextInputLayout

    private lateinit var etFirstName: TextInputEditText
    private lateinit var etLastName: TextInputEditText
    private lateinit var etUsername: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText

    private lateinit var btnConvert: Button
    private lateinit var btnCancel: TextView
    private lateinit var progressBar: ProgressBar

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.dialog_guest_convert, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindViews(view)
        setupListeners()
    }

    private fun bindViews(view: View) {
        tilFirstName = view.findViewById(R.id.tilFirstName)
        tilLastName  = view.findViewById(R.id.tilLastName)
        tilUsername  = view.findViewById(R.id.tilUsername)
        tilEmail     = view.findViewById(R.id.tilEmail)
        tilPassword  = view.findViewById(R.id.tilPassword)

        etFirstName  = view.findViewById(R.id.etFirstName)
        etLastName   = view.findViewById(R.id.etLastName)
        etUsername   = view.findViewById(R.id.etUsername)
        etEmail      = view.findViewById(R.id.etEmail)
        etPassword   = view.findViewById(R.id.etPassword)

        btnConvert   = view.findViewById(R.id.btnConvert)
        btnCancel    = view.findViewById(R.id.btnCancel)
        progressBar  = view.findViewById(R.id.progressBar)
    }

    private fun setupListeners() {
        listOf(etFirstName, etLastName, etUsername, etEmail, etPassword).forEach { et ->
            et.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
                override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
                override fun afterTextChanged(s: Editable?) { clearErrors() }
            })
        }
        btnConvert.setOnClickListener { attemptConvert() }
        btnCancel.setOnClickListener  { dismiss() }
    }

    private fun validate(): Boolean {
        var valid = true

        val firstName = etFirstName.text.toString().trim()
        val lastName  = etLastName.text.toString().trim()
        val username  = etUsername.text.toString().trim()
        val email     = etEmail.text.toString().trim()
        val password  = etPassword.text.toString()

        if (firstName.isEmpty()) {
            tilFirstName.error = getString(R.string.error_required)
            valid = false
        }
        if (lastName.isEmpty()) {
            tilLastName.error = getString(R.string.error_required)
            valid = false
        }
        if (username.length < 3) {
            tilUsername.error = getString(R.string.error_username_short)
            valid = false
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.error = getString(R.string.error_invalid_email)
            valid = false
        }
        if (password.length < 8 ||
            !password.any { it.isUpperCase() } ||
            !password.any { it.isDigit() }) {
            tilPassword.error = getString(R.string.error_password_requirements)
            valid = false
        }

        return valid
    }

    private fun clearErrors() {
        tilFirstName.error = null
        tilLastName.error  = null
        tilUsername.error  = null
        tilEmail.error     = null
        tilPassword.error  = null
    }

    private fun attemptConvert() {
        if (!validate()) return

        val guestToken = SessionManager.getToken() ?: run {
            Toast.makeText(context, getString(R.string.error_no_guest_token), Toast.LENGTH_SHORT).show()
            return
        }

        val request = ConvertGuestRequest(
            firstName  = etFirstName.text.toString().trim(),
            lastName   = etLastName.text.toString().trim(),
            username   = etUsername.text.toString().trim(),
            email      = etEmail.text.toString().trim(),
            password   = etPassword.text.toString(),
            guestToken = guestToken
        )

        setLoading(true)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.api.convertGuest(request)

                withContext(Dispatchers.Main) {
                    setLoading(false)
                    if (response.isSuccessful) {
                        val email = request.email
                        SessionManager.clearSession()
                        dismiss()
                        navigateToVerification(email)
                    } else {
                        Toast.makeText(
                            context,
                            getString(R.string.error_convert_failed),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    setLoading(false)
                    Toast.makeText(
                        context,
                        getString(R.string.error_network),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun navigateToVerification(email: String) {
        val intent = Intent(requireContext(), com.example.fuelify.auth.VerificationActivity::class.java).apply {
            putExtra("email", email)
            putExtra("from_guest_convert", true)
        }
        startActivity(intent)
    }

    private fun setLoading(loading: Boolean) {
        progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        btnConvert.isEnabled   = !loading
        btnConvert.text        = if (loading) "" else getString(R.string.btn_create_account)
    }

    companion object {
        const val TAG = "GuestConvertDialog"

        fun show(fragmentManager: androidx.fragment.app.FragmentManager) {
            if (fragmentManager.findFragmentByTag(TAG) == null) {
                GuestConvertDialog().show(fragmentManager, TAG)
            }
        }
    }
}