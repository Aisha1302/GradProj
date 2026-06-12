package com.example.fuelify.data.models

import com.google.gson.annotations.SerializedName

data class ConvertGuestRequest(
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String,
    @SerializedName("username") val username: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("guest_token") val guestToken: String
)

data class ConvertGuestResponse(
    @SerializedName("message") val message: String,
    @SerializedName("email") val email: String?
)