package hr.ferit.useby.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hr.ferit.useby.data.FoodRepository
import hr.ferit.useby.data.database.FoodEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FoodViewModel(
    private val repository: FoodRepository
) : ViewModel() {

    val allFoodItems = repository.allFoodItems.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun insertFood(food: FoodEntity) {
        viewModelScope.launch {
            repository.insertFood(food)
        }
    }

    fun updateFood(food: FoodEntity) {
        viewModelScope.launch {
            repository.updateFood(food)
        }
    }

    fun deleteFood(food: FoodEntity) {
        viewModelScope.launch {
            repository.deleteFood(food)
        }
    }
}