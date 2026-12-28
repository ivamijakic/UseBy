package hr.ferit.useby.data

import hr.ferit.useby.data.database.FoodDao
import hr.ferit.useby.data.database.FoodEntity
import kotlinx.coroutines.flow.Flow

class FoodRepository(
    private val foodDao: FoodDao
) {

    val allFoodItems: Flow<List<FoodEntity>> =
        foodDao.getAllFoodItems()

    suspend fun insertFood(food: FoodEntity) {
        foodDao.insertFood(food)
    }

    suspend fun updateFood(food: FoodEntity) {
        foodDao.updateFood(food)
    }

    suspend fun deleteFood(food: FoodEntity) {
        foodDao.deleteFood(food)
    }
}