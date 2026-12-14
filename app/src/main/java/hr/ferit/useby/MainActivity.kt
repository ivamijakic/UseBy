

package hr.ferit.useby

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import hr.ferit.useby.ui.theme.AppTheme

data class NavigationItem(
    val title: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AppTheme {
                UseByApp()
            }
        }
    }
}

@Composable
fun UseByApp() {

    val navigationItems = listOf(
        NavigationItem("Home", Icons.Default.Home),
        NavigationItem("Namirnice", Icons.Default.Inventory2),
        NavigationItem("Postavke", Icons.Default.Settings)
    )

    var selectedItem by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                navigationItems.forEachIndexed { index, item ->

                    NavigationBarItem(
                        selected = selectedItem == index,
                        onClick = { selectedItem = index },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title
                            )
                        },
                        label = {
                            Text(item.title)
                        }
                    )
                }
            }
        }
    ) { innerPadding ->

        when (selectedItem) {
            0 -> HomeScreen(
                modifier = Modifier.padding(innerPadding)
            )

            1 -> Text(
                text = "Moje namirnice",
                modifier = Modifier.padding(innerPadding)
            )

            2 -> Text(
                text = "Postavke",
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
