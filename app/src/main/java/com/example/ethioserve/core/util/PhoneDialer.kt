package com.example.ethioserve.core.util

import android.content.Context
import android.content.Intent
import android.net.Uri

object PhoneDialer {
    fun dialPhoneNumber(context: Context, phoneNumber: String) {
        val formattedNumber = PhoneFormatter.formatToEthiopian(phoneNumber)
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$formattedNumber")
        }
        context.startActivity(intent)
    }
}
