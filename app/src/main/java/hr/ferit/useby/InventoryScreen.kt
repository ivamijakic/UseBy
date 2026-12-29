
package hr.ferit.useby

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import hr.ferit.useby.data.database.FoodEntity
import androidx.compose.foundation.clickable

data class InventoryFoodItem(
    val id: Int,
    val name: String,
    val category: String,
    val quantity: String,
    val expiry: String,
    val status: String
)

@Composable
fun InventoryScreen(
    modifier: Modifier = Modifier,
    onAddClick: () -> Unit = {},
    onDeleteClick: (Int) -> Unit = {},
    onEditClick: (InventoryFoodItem) -> Unit = {},
    initialFilter: String = "Sve",
    foodItems: List<InventoryFoodItem>
) {

    val categories = listOf(
        "Sve",
        "Mliječni proizvodi",
        "Voće i povrće",
        "Meso",
        "Ostalo"
    )

    var searchText by remember(initialFilter) {
        mutableStateOf("")
    }

    var selectedCategory by remember(initialFilter) {
        mutableStateOf("Sve")
    }

    var selectedExpiryFilter by remember(initialFilter) {
        mutableStateOf(initialFilter)
    }

    val filteredItems = foodItems.filter { food ->

        val matchesSearch = food.name.contains(
            searchText,
            ignoreCase = true
        )

        val matchesCategory =
            selectedCategory == "Sve" ||
                    food.category == selectedCategory

        val matchesExpiry = when (selectedExpiryFilter) {
            "Uskoro istječe" -> food.status == "soon"
            "Isteklo" -> food.status == "expired"
            else -> true
        }

        matchesSearch && matchesCategory && matchesExpiry
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 24.dp,
                    bottom = 100.dp
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {

                item {
                    Text(
                        text = "Namirnice",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                item {
                    OutlinedTextField(
                        value = searchText,
                        onValueChange = { searchText = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Pretraži namirnice...")
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Pretraživanje"
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp)
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        categories.forEach { category ->
                            FilterChip(
                                selected = selectedCategory == category,
                                onClick = {
                                    selectedCategory = category
                                },
                                label = {
                                    Text(
                                        text = category,
                                        fontWeight = FontWeight.Medium
                                    )
                                },
                                shape = RoundedCornerShape(50.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    labelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                border = null
                            )
                        }
                    }
                }

                item {
                    if (selectedExpiryFilter != "Sve") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedExpiryFilter,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )

                            TextButton(
                                onClick = {
                                    selectedExpiryFilter = "Sve"
                                }
                            ) {
                                Text("Prikaži sve")
                            }
                        }
                    }
                }

                items(
                    items = filteredItems,
                    key = { it.id }
                ) { food ->
                    InventoryFoodCard(
                        food = food,
                        onDeleteClick = {
                            onDeleteClick(food.id)
                        },
                        onEditClick = {
                            onEditClick(food)
                        }
                    )
                }

                if (filteredItems.isEmpty()) {
                    item {
                        Text(
                            text = "Nema pronađenih namirnica.",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }


        FloatingActionButton(
            onClick = onAddClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(
                    end = 20.dp,
                    bottom = 20.dp
                ),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(20.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Dodaj namirnicu"
            )
        }
    }
}

@Composable
fun InventoryFoodCard(
    food: InventoryFoodItem,
    onDeleteClick: () -> Unit = {},
    onEditClick: () -> Unit = {}
)
{

    val badgeColor = when (food.status) {
        "soon" -> MaterialTheme.colorScheme.tertiaryContainer
        "expired" -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.secondaryContainer
    }

    val badgeTextColor = when (food.status) {
        "soon" -> MaterialTheme.colorScheme.onTertiaryContainer
        "expired" -> MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.onSecondaryContainer
    }

    Card(
        modifier = Modifier.fillMaxWidth().clickable{onEditClick()},
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = food.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${food.category}  •  ${food.quantity}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = badgeColor
            ) {
                Text(
                    text = food.expiry,
                    modifier = Modifier.padding(
                        horizontal = 12.dp,
                        vertical = 10.dp
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = badgeTextColor
                )
            }
            IconButton(
                onClick = onDeleteClick
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Obriši namirnicu",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
