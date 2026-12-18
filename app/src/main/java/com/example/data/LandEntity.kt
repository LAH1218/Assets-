package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lands")
data class LandEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val location: String = "",
    val lengthFt: Double,
    val widthFt: Double,
    val purchasePrice: Double,
    val photoPath: String? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val areaSqFt: Double
        get() = lengthFt * widthFt

    val areaShotangsho: Double
        get() = areaSqFt / 435.6

    val areaKatha: Double
        get() = areaSqFt / 720.0

    val pricePerShotangsho: Double
        get() = if (areaShotangsho > 0.0) purchasePrice / areaShotangsho else 0.0
}
