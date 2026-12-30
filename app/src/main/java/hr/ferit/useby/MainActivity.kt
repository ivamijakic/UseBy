package hr.ferit.useby

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import hr.ferit.useby.ui.theme.AppTheme
import androidx.compose.material.icons.filled.ArrowDropDown
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import androidx.lifecycle.ViewModelProvider
import androidx.compose.runtime.collectAsState
import hr.ferit.useby.data.FoodRepository
import hr.ferit.useby.data.database.FoodDatabase
import hr.ferit.useby.ui.viewmodel.FoodViewModel
import hr.ferit.useby.ui.viewmodel.FoodViewModelFactory
import hr.ferit.useby.data.database.FoodEntity
import hr.ferit.useby.SettingsScreen
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

data class NavigationItem(
    val title: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        NotificationHelper.createNotificationChannel(this)

        val notificationWork =
            PeriodicWorkRequestBuilder<ExpiryNotificationWorker>(
                24, TimeUnit.HOURS
            ).build()

        WorkManager.getInstance(applicationContext)
            .enqueueUniquePeriodicWork(
                "expiry_notification_work",
                ExistingPeriodicWorkPolicy.KEEP,
                notificationWork
            )

        val database = FoodDatabase.getDatabase(applicationContext)
        val repository = FoodRepository(database.foodDao())
        val factory = FoodViewModelFactory(repository)

        val foodViewModel = ViewModelProvider(
            this,
            factory
        )[FoodViewModel::class.java]

        setContent {
            var themeMode by remember {
                mutableStateOf(
                    getSharedPreferences("useby_settings", MODE_PRIVATE)
                        .getString("theme_mode", "system") ?: "system"
                )
            }

            val darkTheme = when (themeMode) {
                "light" -> false
                "dark" -> true
                else -> isSystemInDarkTheme()
            }

            AppTheme(darkTheme = darkTheme) {
                UseByApp(
                    foodViewModel = foodViewModel,
                    themeMode = themeMode,
                    onThemeModeChange = { newMode ->
                        themeMode = newMode

                        getSharedPreferences("useby_settings", MODE_PRIVATE)
                            .edit()
                            .putString("theme_mode", newMode)
                            .apply()
                    }
                )
            }
        }
    }
}

fun calculateExpiryInfo(dateText: String): Pair<String, String>? {
    return try {
        val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy.")
        val expiryDate = LocalDate.parse(dateText.trim(), formatter)
        val today = LocalDate.now()

        val daysLeft = ChronoUnit.DAYS.between(
            today,
            expiryDate
        )

        val expiryText = when {
            daysLeft < 0 -> "Isteklo"
            daysLeft == 0L -> "Istječe danas"
            daysLeft == 1L -> "Za 1 dan"
            else -> "Za $daysLeft dana"
        }

        val status = when {
            daysLeft < 0 -> "expired"
            daysLeft <= 3 -> "soon"
            else -> "normal"
        }

        Pair(expiryText, status)

    } catch (e: Exception) {
        null
    }
}

@Composable
fun UseByApp(
    foodViewModel: FoodViewModel,
    themeMode: String,
    onThemeModeChange: (String) -> Unit
) {
    val databaseFoodItems by foodViewModel.allFoodItems.collectAsState()

    val navigationItems = listOf(
        NavigationItem("Home", Icons.Default.Home),
        NavigationItem("Namirnice", Icons.Default.Inventory2),
        NavigationItem("Postavke", Icons.Default.Settings)
    )

    var selectedItem by remember { mutableIntStateOf(0) }

    var selectedExpiryFilter by remember { mutableStateOf("Sve") }

    var showAddDialog by remember { mutableStateOf(false) }

    var showDatePicker by remember { mutableStateOf(false) }

    var showEditDialog by remember { mutableStateOf(false) }

    var selectedFood by remember { mutableStateOf<FoodEntity?>(null) }

    var showEditDatePicker by remember { mutableStateOf(false) }

    var editExpiry by remember { mutableStateOf("") }

    var addError by remember { mutableStateOf("") }
    var editError by remember { mutableStateOf("") }

    var foodName by remember { mutableStateOf("") }
    var foodCategory by remember { mutableStateOf("Ostalo") }
    var foodQuantity by remember { mutableStateOf("") }
    var foodExpiry by remember { mutableStateOf("") }

    val foodItems = databaseFoodItems.map { food ->
        val expiryInfo = calculateExpiryInfo(food.expiryDate)

        InventoryFoodItem(
            id = food.id,
            name = food.name,
            category = food.category,
            quantity = food.quantity,
            expiry = expiryInfo?.first ?: food.expiryDate,
            status = expiryInfo?.second ?: "normal"
        )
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
                foodItems = foodItems,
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
                },
                onAddClick = {
                    addError = ""
                    showAddDialog = true
                },
                onEditClick = { food ->
                    selectedFood = databaseFoodItems.find {
                        it.id == food.id
                    }

                    selectedFood?.let {
                        editExpiry = it.expiryDate
                        editError = ""
                        showEditDialog = true
                    }
                }
                )

            1 -> InventoryScreen(
                modifier = Modifier.padding(innerPadding),
                initialFilter = selectedExpiryFilter,
                foodItems = foodItems,
                onAddClick = {
                    addError = ""
                    showAddDialog = true
                },
                onDeleteClick = { foodId ->
                    val foodToDelete = databaseFoodItems.find {
                        it.id == foodId
                    }

                    foodToDelete?.let {
                        foodViewModel.deleteFood(it)
                    }
                },
                onEditClick = { food ->
                    selectedFood = databaseFoodItems.find {
                        it.id == food.id
                    }

                    selectedFood?.let {
                        editExpiry = it.expiryDate
                        editError = ""
                        showEditDialog = true
                    }
                }
            )

            2 -> SettingsScreen(
                modifier = Modifier.padding(innerPadding),
                themeMode = themeMode,
                onThemeModeChange = onThemeModeChange
            )
        }
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = {
                    foodName = ""
                    foodCategory = "Ostalo"
                    foodQuantity = ""
                    foodExpiry = ""
                    addError = ""

                    showAddDialog = false
                },
                title = {
                    Text("Dodaj namirnicu")
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = foodName,
                            onValueChange = { foodName = it },
                            label = { Text("Naziv namirnice") },
                            singleLine = true
                        )

                        var categoryExpanded by remember {
                            mutableStateOf(false)
                        }

                        Box {
                            OutlinedTextField(
                                value = foodCategory,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Kategorija") },
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
                                            categoryExpanded = !categoryExpanded
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ArrowDropDown,
                                            contentDescription = "Odaberi kategoriju"
                                        )
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            DropdownMenu(
                                expanded = categoryExpanded,
                                onDismissRequest = {
                                    categoryExpanded = false
                                }
                            ) {
                                listOf(
                                    "Mliječni proizvodi",
                                    "Voće i povrće",
                                    "Meso",
                                    "Ostalo"
                                ).forEach { category ->
                                    DropdownMenuItem(
                                        text = { Text(category) },
                                        onClick = {
                                            foodCategory = category
                                            categoryExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = foodQuantity,
                            onValueChange = { foodQuantity = it },
                            label = { Text("Količina (npr. 2 kom, 1 l)") },
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = foodExpiry,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Datum isteka") },
                            placeholder = { Text("Odaberi datum") },
                            trailingIcon = {
                                TextButton(
                                    onClick = {
                                        showDatePicker = true
                                    }
                                ) {
                                    Text("Kalendar")
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        if (addError.isNotEmpty()) {
                            Text(
                                text = addError,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            when {
                                foodName.isBlank() -> {
                                    addError = "Unesi naziv namirnice."
                                }

                                foodQuantity.isBlank() -> {
                                    addError = "Unesi količinu namirnice."
                                }

                                foodExpiry.isBlank() -> {
                                    addError = "Odaberi datum isteka."
                                }

                                calculateExpiryInfo(foodExpiry) == null -> {
                                    addError = "Datum nije ispravan."
                                }

                                else -> {
                                    val expiryInfo = calculateExpiryInfo(foodExpiry)!!

                                    val newFood = FoodEntity(
                                        name = foodName.trim(),
                                        category = foodCategory,
                                        quantity = foodQuantity.trim(),
                                        expiryDate = foodExpiry,
                                        status = expiryInfo.second
                                    )

                                    foodViewModel.insertFood(newFood)

                                    foodName = ""
                                    foodCategory = "Ostalo"
                                    foodQuantity = ""
                                    foodExpiry = ""
                                    addError = ""
                                    showAddDialog = false
                                }
                            }
                        }
                    ) {
                        Text("Spremi")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            foodName = ""
                            foodCategory = "Ostalo"
                            foodQuantity = ""
                            foodExpiry = ""
                            addError = ""

                            showAddDialog = false
                        }
                    ) {
                        Text("Odustani")
                    }
                }
            )
        }

        if (showEditDialog && selectedFood != null) {
            val food = selectedFood!!

            var editName by remember(food.id) {
                mutableStateOf(food.name)
            }

            var editCategory by remember(food.id) {
                mutableStateOf(food.category)
            }

            var editQuantity by remember(food.id) {
                mutableStateOf(food.quantity)
            }

            AlertDialog(
                onDismissRequest = {
                    showEditDialog = false
                    selectedFood = null
                    showEditDatePicker = false
                    editError = ""
                },
                title = {
                    Text("Uredi namirnicu")
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text("Naziv namirnice") },
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = editCategory,
                            onValueChange = { editCategory = it },
                            label = { Text("Kategorija") },
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = editQuantity,
                            onValueChange = { editQuantity = it },
                            label = { Text("Količina") },
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = editExpiry,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Datum isteka") },
                            placeholder = { Text("Odaberi datum") },
                            trailingIcon = {
                                TextButton(
                                    onClick = {
                                        showEditDatePicker = true
                                    }
                                ) {
                                    Text("Kalendar")
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        if (editError.isNotEmpty()) {
                            Text(
                                text = editError,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val expiryInfo = calculateExpiryInfo(editExpiry)

                            when {
                                editName.isBlank() -> {
                                    editError = "Unesi naziv namirnice."
                                }

                                editQuantity.isBlank() -> {
                                    editError = "Unesi količinu namirnice."
                                }

                                editExpiry.isBlank() -> {
                                    editError = "Odaberi datum isteka."
                                }

                                expiryInfo == null -> {
                                    editError = "Datum nije ispravan."
                                }

                                else -> {
                                    val updatedFood = food.copy(
                                        name = editName.trim(),
                                        category = editCategory,
                                        quantity = editQuantity.trim(),
                                        expiryDate = editExpiry,
                                        status = expiryInfo!!.second
                                    )

                                    foodViewModel.updateFood(updatedFood)

                                    showEditDialog = false
                                    selectedFood = null
                                    showEditDatePicker = false
                                    editError = ""
                                }
                            }
                        }
                    ) {
                        Text("Spremi promjene")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showEditDialog = false
                            selectedFood = null
                            showEditDatePicker = false
                            editError = ""
                        }
                    ) {
                        Text("Odustani")
                    }
                }
            )
        }

        if (showDatePicker) {
            val datePickerState = rememberDatePickerState()

            DatePickerDialog(
                onDismissRequest = {
                    showDatePicker = false
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                val selectedDate = Instant
                                    .ofEpochMilli(millis)
                                    .atZone(ZoneId.of("UTC"))
                                    .toLocalDate()

                                val formatter = DateTimeFormatter.ofPattern(
                                    "dd.MM.yyyy."
                                )

                                foodExpiry = selectedDate.format(formatter)
                            }

                            showDatePicker = false
                        }
                    ) {
                        Text("Potvrdi")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showDatePicker = false
                        }
                    ) {
                        Text("Odustani")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }

        if (showEditDatePicker) {
            val editDatePickerState = rememberDatePickerState()

            DatePickerDialog(
                onDismissRequest = {
                    showEditDatePicker = false
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            editDatePickerState.selectedDateMillis?.let { millis ->
                                val selectedDate = Instant
                                    .ofEpochMilli(millis)
                                    .atZone(ZoneId.of("UTC"))
                                    .toLocalDate()

                                val formatter = DateTimeFormatter.ofPattern(
                                    "dd.MM.yyyy."
                                )

                                editExpiry = selectedDate.format(formatter)
                            }

                            showEditDatePicker = false
                        }
                    ) {
                        Text("Potvrdi")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showEditDatePicker = false
                        }
                    ) {
                        Text("Odustani")
                    }
                }
            ) {
                DatePicker(state = editDatePickerState)
            }
        }
    }
}
