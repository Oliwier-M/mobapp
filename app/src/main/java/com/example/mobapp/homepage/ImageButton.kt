import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp


@Composable
fun ImageButton(
    imageID: Int,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
){
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(30.dp))
            .size(width = 390.dp, height = 120.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ){
        Image(
            painter = painterResource(id = imageID),
            contentDescription = text,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Text(
            text = text,
            style = MaterialTheme.typography.headlineLarge.copy(
                shadow = Shadow(color = Color.Black, offset = Offset(5f, 5f), blurRadius = 3f),
            ),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.background
        )
    }
}

//@Preview(showBackground = true)
//@Composable
//fun ImageButtonPreview() {
//    ImageButton(
//        imageID = android.R.drawable.ic_menu_camera, // use a built-in resource for preview
//        text = "Camera",
//        onClick = {},
//        modifier = Modifier.size(150.dp)
//    )
//}