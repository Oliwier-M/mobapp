package com.example.mobapp.login.SignUp

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat.startActivity
import com.example.mobapp.main.MainActivity

import com.example.mobapp.R
import com.example.mobapp.login.LogIn.LoginActivity
import com.example.mobapp.ui.theme.MoBTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import androidx.lifecycle.lifecycleScope
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.auth
import com.google.firebase.database.database
import com.google.firebase.firestore.auth.User
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext



/**
 * Composable function that displays a registration form.
 * Users can input their name, surname, email, password, and repeat password.
 * Upon successful registration, the user is redirected to the main activity.
 * @see RegisterCredentials
 * @see checkCredentials
 */
@Composable
fun RegisterForm() {
    var credentials by remember { mutableStateOf(RegisterCredentials()) }
    val context = LocalContext.current

    val annotatedText = buildAnnotatedString {
        append("Already have an account? ")
        withStyle(style = SpanStyle(color = Color.Blue)) { append("Sign In") }
    }

    Surface {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 30.dp)
        ) {
            val image: Painter =
                painterResource(id = R.drawable.icon)
            Image(
                painter = image,
                contentDescription = null,
                modifier = Modifier
                    .size(200.dp)
                    .padding(bottom = 20.dp)
            )
            Text(text = "Create an account", style = TextStyle(fontSize = 30.sp), modifier = Modifier.padding(bottom = 5.dp))
            Text(text = "Register and start your tests", style = TextStyle(fontSize = 15.sp, color = Color.Gray), modifier = Modifier.padding(bottom = 40.dp))
//            Row {
//                NameField(value = credentials.name, onChange = { data -> credentials = credentials.copy(name = data) })
//                Spacer(modifier = Modifier.width(20.dp))
//                SurnameField(value = credentials.surname, onChange = { data -> credentials = credentials.copy(surname = data) })
//            }
//            Spacer(modifier = Modifier.height(20.dp))
            EmailField(value = credentials.email, onChange = { data -> credentials = credentials.copy(email = data) })
            Spacer(modifier = Modifier.height(20.dp))
            PasswordField(value = credentials.password, onChange = { data -> credentials = credentials.copy(password = data) }, submit = { checkCredentials(credentials, context) })
            Spacer(modifier = Modifier.height(20.dp))
            RepeatPasswordField(value = credentials.repeatPassword, onChange = { data -> credentials = credentials.copy(repeatPassword = data) }, submit = { checkCredentials(credentials, context) })
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = { checkCredentials(credentials, context) },
                enabled = credentials.isNotEmpty(),
                shape = RoundedCornerShape(30.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
            ) {
                Text(text = "SIGN UP", style = TextStyle(Color.White))
            }
            Spacer(modifier = Modifier.height(30.dp))
            Text(
                text = annotatedText,
                fontSize = 16.sp,
                modifier = Modifier.clickable {
                    val intent = Intent(context, LoginActivity::class.java)
                    context.startActivity(intent)
                }
            )
        }
    }
}

fun checkCredentials(
    credentials: RegisterCredentials,
    context: Context
) {
    if (credentials.isNotEmpty() &&
        credentials.password == credentials.repeatPassword
    ) {
        FirebaseAuth.getInstance()
            .createUserWithEmailAndPassword(
                credentials.email,
                credentials.password
            )
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(
                        context,
                        "Registration successful", // TODO: "check your email to verify the account" and add this functionality
                        Toast.LENGTH_LONG
                    ).show()

                    val intent = Intent(context, LoginActivity::class.java)
                    intent.flags =
                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    context.startActivity(intent)

                } else {
                    Toast.makeText(
                        context,
                        task.exception?.localizedMessage
                            ?: "Registration failed",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    } else {
        Toast.makeText(
            context,
            "Passwords don't match or credentials are missing",
            Toast.LENGTH_LONG
        ).show()
    }
}

//
//
//fun registerUser(
//    email: String,
//    password: String,
//    context: Context
//) {
//    val auth = FirebaseAuth.getInstance()
//
//    auth.createUserWithEmailAndPassword(email, password)
//        .addOnCompleteListener { task ->
//            if (task.isSuccessful) {
//                showToast(context, "Registration successful")
//
//                // Go to login screen
//                val intent = Intent(context, LoginActivity::class.java)
//                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
//                context.startActivity(intent)
//
//            } else {
//                val errorMessage = when (task.exception) {
//                    is FirebaseAuthUserCollisionException ->
//                        "An account with this email already exists"
//
//                    is FirebaseAuthWeakPasswordException ->
//                        "Password is too weak"
//
//                    else ->
//                        task.exception?.localizedMessage ?: "Registration failed"
//                }
//
//                showToast(context, errorMessage)
//            }
//        }
//}
//
//
//
//
//
//
//
//







//
//
//
//
///**
// * Function to validate user credentials and initiate registration process.
// * If credentials are valid and passwords match, attempts to create user account using Firebase authentication.
// * Displays a toast message on success or failure.
// * @param credentials User registration data including name, surname, email, password, and repeat password.
// * @param context The context used to start activities and display toast messages.
// * @see RegisterCredentials
// * @see FirebaseAuth
// */
//
//fun checkCredentials(credentials: RegisterCredentials, context: Context) {
//    if (credentials.isNotEmpty() && credentials.password == credentials.repeatPassword) {
//        val auth = FirebaseAuth.getInstance()
//        val firestore = FirebaseFirestore.getInstance()
//
//        auth.createUserWithEmailAndPassword(credentials.email, credentials.password)
//            .addOnCompleteListener(context as Activity) { task ->
//                if (task.isSuccessful) {
//                    val userId = auth.currentUser?.uid
//
//                    if (userId != null) {
//                        val user = hashMapOf(
//                            "email" to credentials.email,
//                            "role" to "patient"
//                        )
//
//                        firestore.collection("users").document(userId).set(user)
//                            .addOnSuccessListener {
//                                Log.e("TEST", "does it even enter this loop")
//                                Toast.makeText(context, "User registered successfully!", Toast.LENGTH_SHORT).show()
//
//                                context.startActivity(Intent(context, MainActivity::class.java))
//                                context.finish()
//                            }
//                            .addOnFailureListener { e ->
//                                Toast.makeText(context, "Failed to save user: ${e.message}", Toast.LENGTH_SHORT).show()
//                            }
//                    } else {
//                        Toast.makeText(context, "User ID is null. Registration failed.", Toast.LENGTH_SHORT).show()
//                    }
//                } else {
//                    Toast.makeText(context, "Registration Failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
//                }
//            }
//    } else {
//        Toast.makeText(context, "Passwords do not match or fields are empty.", Toast.LENGTH_SHORT).show()
//    }
//}
//
//private fun addUserToFirebase(userId: String?) {
//    val database = Firebase.database
//    val usersRef = database.getReference("users")
//    val user = userId?.let { User(it, email) }
//    if (userId != null) {
//        usersRef.child(userId).setValue(user)
//            .addOnSuccessListener {
//                Log.d("firebase", "User added to database")
//            }
//            .addOnFailureListener { exception ->
//                Log.e("firebase", "Failed to add user to database", exception)
//            }
//    }
//}
//
//private fun createUser(email: String, password: String) {
//    lateinit var auth: FirebaseAuth
//    auth = Firebase.auth
//    auth.createUserWithEmailAndPassword(email, password)
//        .addOnCompleteListener(this) { task ->
//            if (task.isSuccessful) {
//                val id = auth.currentUser?.uid
//                addUserToFirebase(id)
//                Toast.makeText(this, "User created", Toast.LENGTH_SHORT).show()
//                val intent = Intent(this, LoginActivity::class.java)
//                intent.putExtra("email", email)
//                startActivity(intent)
//                this.finish()
//            } else {
//                Toast.makeText(this, "User with this email already exists.", Toast.LENGTH_SHORT)
//                    .show()
//            }
//        }
//}
