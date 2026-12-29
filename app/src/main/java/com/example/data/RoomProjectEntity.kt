package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "room_projects")
data class RoomProjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val originalImagePath: String,
    val clearedImagePath: String? = null,
    val stagedImagePath: String? = null,
    val status: String = RoomStatus.PENDING_CLEAR.name,
    val lastError: String? = null,
    val placementNotes: String = "",
    val selectedBundleJson: String = "[]",
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    val statusEnum: RoomStatus
        get() = runCatching { RoomStatus.valueOf(status) }.getOrDefault(RoomStatus.PENDING_CLEAR)

    val isCleared: Boolean
        get() = !clearedImagePath.isNullOrBlank() &&
            (statusEnum == RoomStatus.CLEARED ||
                statusEnum == RoomStatus.STAGING ||
                statusEnum == RoomStatus.STAGED)
}
