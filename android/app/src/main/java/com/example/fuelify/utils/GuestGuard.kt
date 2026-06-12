package com.example.fuelify.utils

import androidx.fragment.app.FragmentManager
import com.example.fuelify.auth.network.SessionManager
import com.example.fuelify.dialogs.GuestConvertDialog

object GuestGuard {

    fun check(fragmentManager: FragmentManager): Boolean {
        return if (SessionManager.isGuest()) {
            GuestConvertDialog.show(fragmentManager)
            true
        } else {
            false
        }
    }
}