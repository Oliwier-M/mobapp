import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mobapp.R
import com.example.mobapp.assessmentpage.AssessmentActivity
import com.example.mobapp.assessmentpage.AssessmentForm
import com.example.mobapp.navigate.Navigate
import com.example.mobapp.navtopbar.NavTopBar


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePage() {
    // TODO: if logged in - history if not - alternate text, history button blocked
    var historyText = "History"

    val context = LocalContext.current

    NavTopBar(
        onBackClick = {/* TODO */},
        onProfileClick = {/* TODO */},
        onLoginClick = {/* TODO */}
    ) {innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding)
                .fillMaxSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.tertiary),
                        start = Offset(1800f, 1800f),
                        end = Offset(1800f, 0f)
                    )

                ),
            verticalArrangement = Arrangement.spacedBy(16.dp)

        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)){
                Text(
                    text = "Welcome!",
                    style = MaterialTheme.typography.displayMedium
                )
                Text(
                    text = "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Morbi dictum dui nibh, a posuere metus gravida ut. In sodales blandit ligula, quis fermentum ex porttitor vel.",
                    style = MaterialTheme.typography.titleLarge
                )}

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 50.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ){
                    ButtonsList(
                        items = listOf(
                            ButtonItem(
                                imageID = R.drawable.assesment_button,
                                text = "Begin Assesment",
                                onClick = { Navigate.navigateFolderSelect(context) }
                            ),
                            ButtonItem(
                                imageID = R.drawable.cancer_button,
                                text = "About ABCD method",
                                onClick = { /* TODO */ }
                            ),
                            ButtonItem(
                                imageID = R.drawable.history_button,
                                text = historyText,
                                onClick = { /* TODO */ }
                            )
                        )
                    )}}
        }
    }
}



