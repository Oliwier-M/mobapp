package com.example.mobapp.login.LogIn

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.lifecycle.lifecycleScope
import com.example.mobapp.main.MainActivity
import com.example.mobapp.R
import com.example.mobapp.login.SignUp.RegisterActivity
import com.example.mobapp.ui.theme.MoBTheme
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Composable function that displays the login form.
 */
@Composable
fun LogInForm() {
    var credentials by remember {
        mutableStateOf(Credentials())
    }
    val context = LocalContext.current
    val activity = context as? ComponentActivity

    val annotatedText = buildAnnotatedString {
        append("Don't have an account? ")
        withStyle(style = SpanStyle(color = Color.Blue)) {
            append("Sign Up")
        }
    }

    Surface {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 30.dp)
        ) {


            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
            ) {
                val image: Painter =
                    painterResource(id = R.drawable.icon)
                Image(
                    painter = image,
                    contentDescription = null,
                    modifier = Modifier
                        .size(130.dp)
                        .padding(bottom = 20.dp, end = 10.dp)
                )
                Text(
                    text = "Malignant\nor\nBenign",
                    style = TextStyle(fontSize = 30.sp),
                    modifier = Modifier.padding(bottom = 20.dp)
                )

            }

            Text(
                text = "Log In",
                style = TextStyle(fontSize = 30.sp),
                modifier = Modifier
                    .padding(bottom = 20.dp)
            )

            LogInField(
                value = credentials.login,
                onChange = { data -> credentials = credentials.copy(login = data) }
            )
            Spacer(modifier = Modifier.height(30.dp))
            PasswordField(
                value = credentials.pwd,
                onChange = { data -> credentials = credentials.copy(pwd = data) },
                submit = {  activity?.let { checkCredentials(credentials, context) }}
            )
            Spacer(modifier = Modifier.height(30.dp))
            Button(
                onClick = {  activity?.let { checkCredentials(credentials, context) }},
                enabled = credentials.isNotEmpty(),
                shape = RoundedCornerShape(30.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black
                )
            ) {
                Text(text = "Log In", style = TextStyle(Color.White))
            }
            Spacer(modifier = Modifier.height(30.dp))
            Button(
                onClick = {  activity?.let { checkCredentials(credentials, context) }},
                enabled = credentials.isNotEmpty(),
                shape = RoundedCornerShape(30.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black
                )
            ) {
                Text(text = "Start as guest", style = TextStyle(Color.White))
            }
            Spacer(modifier = Modifier.height(30.dp))
            Text(
                text = annotatedText,
                fontSize = 16.sp,
                modifier = Modifier.clickable {
                    val intent = Intent(context, RegisterActivity::class.java)
                    context.startActivity(intent)
                    (context as Activity).finish()
                }
            )
        }
    }
}
/**
 * Checks the provided credentials and attempts to log in the user.
 *
 * @param credentials The user's login credentials.
 * @param context The context in which this function is called.
 */
fun checkCredentials(credentials: Credentials, activity: ComponentActivity) {
    if (credentials.isNotEmpty()) {
        val auth = FirebaseAuth.getInstance()

        activity.lifecycleScope.launch(Dispatchers.IO) {
            try {
                auth.signInWithEmailAndPassword(credentials.login, credentials.pwd).await()

                withContext(Dispatchers.Main) {
                    activity.startActivity(Intent(activity, MainActivity::class.java))
                    activity.finish()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(activity, "Login failed: ${e.message}", Toast.LENGTH_SHORT)
                        .show()
                }
            }
        }
    } else {
        Toast.makeText(activity, "Wrong credentials", Toast.LENGTH_SHORT).show()
    }
}


/**
 * Preview of the LogInForm composable function with light theme.
 */
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LogInFormPreview() {
    MoBTheme() {
        LogInForm()
    }
}

/**
 * Preview of the LogInForm composable function with dark theme.
 */
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LogInFormPreviewDark() {
    MoBTheme(darkTheme = true) {
        MoBTheme {
            LogInForm()
        }
    }
}

