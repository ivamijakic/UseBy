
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

    var selectedItem by remember {
        mutableIntStateOf(0)
    }

    var selectedExpiryFilter by remember {
        mutableStateOf("Sve")
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                navigationItems.forEachIndexed { index, item ->

                    NavigationBarItem(
                        selected = selectedItem == index,
                        onClick = {
                            selectedItem = index

                            if (index == 1) {
                                selectedExpiryFilter = "Sve"
                            }
                        },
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
                modifier = Modifier.padding(innerPadding),
                onTotalClick = {
                    selectedExpiryFilter = "Sve"
                    selectedItem = 1
                },
                onSoonClick = {
                    selectedExpiryFilter = "Uskoro istječe"
                    selectedItem = 1
                },
                onExpiredClick = {
                    selectedExpiryFilter = "Isteklo"
                    selectedItem = 1
                }
            )

            1 -> InventoryScreen(
                modifier = Modifier.padding(innerPadding),
                initialFilter = selectedExpiryFilter
            )

            2 -> Text(
                text = "Postavke",
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
