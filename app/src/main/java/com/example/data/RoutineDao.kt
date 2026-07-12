package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

@Dao
interface RoutineDao {

    @Query("SELECT * FROM routines ORDER BY id DESC")
    fun getAllRoutines(): Flow<List<Routine>>

    @Query("SELECT * FROM routines WHERE id = :id")
    fun getRoutineById(id: Int): Flow<Routine?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: Routine): Long

    @Query("DELETE FROM routines WHERE id = :id")
    suspend fun deleteRoutineById(id: Int)

    @Query("UPDATE routines SET isArchived = :isArchived WHERE id = :id")
    suspend fun updateArchiveStatus(id: Int, isArchived: Boolean)

    @Query("UPDATE routines SET name = :newName WHERE id = :id")
    suspend fun updateRoutineName(id: Int, newName: String)

    // Check-in queries
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckIn(checkIn: CheckIn)

    @Query("DELETE FROM check_ins WHERE routineId = :routineId AND dayOffset = :dayOffset")
    suspend fun deleteCheckIn(routineId: Int, dayOffset: Int)

    @Query("SELECT * FROM check_ins WHERE routineId = :routineId")
    fun getCheckInsForRoutine(routineId: Int): Flow<List<CheckIn>>

    @Query("SELECT * FROM check_ins")
    fun getAllCheckIns(): Flow<List<CheckIn>>
}
