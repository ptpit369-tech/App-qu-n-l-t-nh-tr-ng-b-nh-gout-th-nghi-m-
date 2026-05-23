package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "uric_acid_entries")
data class UricAcidEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val levelMgDl: Double, // Uric acid level in mg/dL (e.g., 6.5)
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String = ""
)

@Entity(tableName = "gout_flare_entries")
data class GoutFlareEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val painLevel: Int, // Pain level scale: 1 (rất nhẹ) to 10 (cực kỳ đau)
    val jointLocation: String, // E.g., Ngón chân cái, Cổ chân, Đầu gối
    val triggers: String = "", // E.g., bia, hải sản, đỏ thịt, stress
    val notes: String = "",
    val isCompleted: Boolean = false // Whether the flare pain has ceased
)

@Entity(tableName = "water_logs")
data class WaterLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amountMl: Int, // e.g. 250, 500
    val timestamp: Long = System.currentTimeMillis()
)
