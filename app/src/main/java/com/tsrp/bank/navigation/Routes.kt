package com.tsrp.bank.navigation

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val FORGOT = "forgot"

    const val MAIN = "main"                       // host with bottom bar
    const val HOME = "home"
    const val ACCOUNTS = "accounts"
    const val CARDS = "cards"
    const val NOTIFICATIONS = "notifications"
    const val PROFILE = "profile"

    const val TRANSFER = "transfer"
    const val TRANSFER_INTERNAL = "transfer/internal"
    const val TRANSFER_BENEFICIARY = "transfer/beneficiary"
    const val TRANSFER_QUICK = "transfer/quick"
    const val STATEMENT = "statement/{accountNumber}"
    fun statement(acc: String) = "statement/$acc"

    const val BENEFICIARIES = "beneficiaries"
    const val QR_PAY = "qr_pay"
}