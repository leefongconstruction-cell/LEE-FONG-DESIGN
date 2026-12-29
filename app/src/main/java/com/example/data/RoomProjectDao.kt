package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RoomProjectDao {
    @Query("SELECT * FROM room_projects ORDER BY updatedAtMillis DESC")
    fun observeAllProjects(): Flow<List<RoomProjectEntity>>

    @Query("SELECT * FROM room_projects WHERE id = :id LIMIT 1")
    suspend fun getProjectById(id: Long): RoomProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: RoomProjectEntity): Long

    @Update
    suspend fun updateProject(project: RoomProjectEntity)

    @Delete
    suspend fun deleteProject(project: RoomProjectEntity)
}
