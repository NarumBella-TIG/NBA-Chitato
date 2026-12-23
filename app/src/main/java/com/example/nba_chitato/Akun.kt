package com.example.nba_chitato

import android.content.Context

// Username akun yang sedang login, disimpan AuthActivity di SharedPreferences.
// Dipakai sebagai pemilik data transaksi dan kantong.
fun usernameLogin(context: Context): String {
    val sharedPref = context.getSharedPreferences("user_pref", Context.MODE_PRIVATE)
    return sharedPref.getString("username", "").toString()
}
