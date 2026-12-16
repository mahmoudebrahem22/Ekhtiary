package com.ekhtiary.app

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ekhtiary.app.data.AppDatabase
import com.ekhtiary.app.data.AppFeedback
import com.ekhtiary.app.data.Laptop
import com.ekhtiary.app.data.Repository
import com.ekhtiary.app.data.Review
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class Stage { Splash, Login, Main }

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = Repository(AppDatabase.get(app))

    var stage by mutableStateOf(Stage.Splash)
    var isArabic by mutableStateOf(true)
    var darkOverride by mutableStateOf<Boolean?>(null)
    var query by mutableStateOf("")
    var tab by mutableIntStateOf(0)
    var detailId by mutableStateOf<Long?>(null)
    val selected = mutableStateListOf<Long>()

    val laptops: StateFlow<List<Laptop>> = repo.laptops
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val feedback: StateFlow<List<AppFeedback>> = repo.feedback
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addFeedback(name: String, deviceType: String, rating: Int) {
        viewModelScope.launch { repo.addFeedback(AppFeedback(name = name, deviceType = deviceType, rating = rating)) }
    }

    fun logout() {
        detailId = null
        tab = 0
        stage = Stage.Login
    }

    init {
        viewModelScope.launch { repo.seedIfEmpty() }
    }

    fun reviewsFor(laptopId: Long): Flow<List<Review>> = repo.reviews(laptopId)

    fun toggleCompare(id: Long) {
        if (selected.contains(id)) selected.remove(id) else selected.add(id)
    }

    fun addReview(laptopId: Long, author: String, rating: Int, comment: String) {
        viewModelScope.launch {
            repo.addReview(Review(laptopId = laptopId, author = author, rating = rating, comment = comment))
        }
    }
}
