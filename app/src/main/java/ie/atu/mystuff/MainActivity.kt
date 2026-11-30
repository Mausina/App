package ie.atu.mystuff

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ie.atu.mystuff.ui.MyStuffApp
import ie.atu.mystuff.ui.theme.MyStuffTheme

// The only activity of the app, every screen is a Compose screen inside it
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyStuffTheme {
                MyStuffApp()
            }
        }
    }
}
