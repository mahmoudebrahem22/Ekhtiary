package com.ekhtiary.app.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface LaptopDao {
    @Query("SELECT * FROM Laptop ORDER BY brand, model")
    fun observeLaptops(): Flow<List<Laptop>>

    @Query("SELECT COUNT(*) FROM Laptop")
    suspend fun count(): Int

    @Insert
    suspend fun insertLaptops(items: List<Laptop>)

    @Query("SELECT * FROM Review WHERE laptopId = :laptopId ORDER BY id DESC")
    fun observeReviews(laptopId: Long): Flow<List<Review>>

    @Insert
    suspend fun insertReview(review: Review)

    @Insert
    suspend fun insertReviews(items: List<Review>)

    @Query("SELECT * FROM AppFeedback ORDER BY id DESC")
    fun observeFeedback(): Flow<List<AppFeedback>>

    @Insert
    suspend fun insertFeedback(feedback: AppFeedback)
}

@Database(entities = [Laptop::class, Review::class, AppFeedback::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): LaptopDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ekhtiary-local.db"
                ).fallbackToDestructiveMigration().build().also { instance = it }
            }
    }
}
