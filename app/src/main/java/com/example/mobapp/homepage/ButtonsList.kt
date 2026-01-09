import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun ButtonsList(
//    titles: List<String>,
//    imageIDlist: List<Int>,
    items: List<ButtonItem>

){
    for (item in items){
        ImageButton(
            imageID = item.imageID,
            text = item.text,
            onClick = item.onClick
        )
    }
}