package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class RoutineRepository(private val routineDao: RoutineDao) {
    
    fun getAllRoutinesWithProgress(): Flow<List<RoutineWithProgress>> {
        val routinesFlow = routineDao.getAllRoutines()
        val checkInsFlow = routineDao.getAllCheckIns()
        
        return combine(routinesFlow, checkInsFlow) { routines, allCheckIns ->
            val checkInsByRoutine = allCheckIns.groupBy { it.routineId }
            routines.map { routine ->
                RoutineWithProgress(
                    routine = routine,
                    checkIns = checkInsByRoutine[routine.id] ?: emptyList()
                )
            }
        }
    }

    fun getRoutineWithProgress(id: Int): Flow<RoutineWithProgress?> {
        val routineFlow = routineDao.getRoutineById(id)
        val checkInsFlow = routineDao.getCheckInsForRoutine(id)

        return combine(routineFlow, checkInsFlow) { routine, checkIns ->
            if (routine == null) null
            else RoutineWithProgress(routine, checkIns)
        }
    }
    
    fun getAllCheckIns(): Flow<List<CheckIn>> = routineDao.getAllCheckIns()

    suspend fun insertRoutine(routine: Routine) = routineDao.insertRoutine(routine)

    suspend fun deleteRoutine(id: Int) = routineDao.deleteRoutineById(id)

    suspend fun toggleArchive(id: Int, isArchived: Boolean) = routineDao.updateArchiveStatus(id, isArchived)

    suspend fun updateRoutineName(id: Int, newName: String) = routineDao.updateRoutineName(id, newName)

    suspend fun completeDay(routineId: Int, dayOffset: Int, text: String = "", photoUris: String = "") {
        routineDao.insertCheckIn(CheckIn(routineId = routineId, dayOffset = dayOffset, text = text, photoUris = photoUris))
    }

    suspend fun undoDay(routineId: Int, dayOffset: Int) {
        routineDao.deleteCheckIn(routineId, dayOffset)
    }
}
