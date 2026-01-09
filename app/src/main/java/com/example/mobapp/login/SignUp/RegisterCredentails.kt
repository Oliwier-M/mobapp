package com.example.mobapp.login.SignUp

// Example usage:
data class RegisterCredentials(
//    var name: String = "",
//    var surname: String = "",
    var email: String = "",
    var password: String = "",
    var repeatPassword: String = "",
    var remember: Boolean = false
) {

    // Checking if credentials are not empty
//    name.isNotEmpty() && surname.isNotEmpty() &&
    fun isNotEmpty(): Boolean {
        return email.isNotEmpty() && password.isNotEmpty() && repeatPassword.isNotEmpty()
    }
}