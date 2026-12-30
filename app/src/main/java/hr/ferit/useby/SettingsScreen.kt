
package hr.ferit.useby

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    themeMode: String,
    onThemeModeChange: (String) -> Unit
) {
    Column(
        modifier = modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "Postavke",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Izgled aplikacije",
            style = MaterialTheme.typography.titleMedium
        )

        Text("Odaberi temu aplikacije:")

        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = themeMode == "light",
                    onClick = { onThemeModeChange("light") }
                )
                Text("Svijetla tema")
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = themeMode == "dark",
                    onClick = { onThemeModeChange("dark") }
                )
                Text("Tamna tema")
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = themeMode == "system",
                    onClick = { onThemeModeChange("system") }
                )
                Text("Prema postavkama uređaja")
            }
        }
    }
}
