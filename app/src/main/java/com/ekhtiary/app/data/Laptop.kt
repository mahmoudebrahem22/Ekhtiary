package com.ekhtiary.app.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity
data class Laptop(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val brand: String,
    val model: String,
    val price: Double,
    val cpu: String,
    val ram: String,
    val storage: String,
    val gpu: String,
    val display: String
)

@Entity(indices = [Index("laptopId")])
data class Review(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val laptopId: Long,
    val author: String,
    val rating: Int,
    val comment: String
)

@Entity
data class AppFeedback(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val deviceType: String,
    val rating: Int
)
