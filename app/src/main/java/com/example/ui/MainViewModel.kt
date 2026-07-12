package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Routine
import com.example.data.RoutineRepository
import com.example.data.RoutineWithProgress
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: RoutineRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = RoutineRepository(database.routineDao())
    }

    val routinesWithProgress: StateFlow<List<RoutineWithProgress>> = repository.getAllRoutinesWithProgress()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addRoutine(
        name: String,
        durationDays: Int,
        startDateMillis: Long,
        colorPrimary: Long,
        iconName: String,
        notes: String,
        category: String
    ) {
        viewModelScope.launch {
            repository.insertRoutine(
                Routine(
                    name = name,
                    durationDays = durationDays,
                    startDateMillis = startDateMillis,
                    colorPrimary = colorPrimary,
                    iconName = iconName,
                    notes = notes,
                    category = category
                )
            )
        }
    }

    fun completeDay(routineId: Int, dayOffset: Int, text: String = "", photoUris: String = "") {
        viewModelScope.launch {
            var index = 0
            val copiedUris = photoUris.split(",").filter { it.isNotBlank() }.map { uriStr ->
                if (uriStr.startsWith("content://")) {
                    try {
                        val uri = android.net.Uri.parse(uriStr)
                        val inputStream = getApplication<Application>().contentResolver.openInputStream(uri)
                        val fileName = "routine_${routineId}_day_${dayOffset}_${System.currentTimeMillis()}_${index++}.jpg"
                        val file = java.io.File(getApplication<Application>().filesDir, fileName)
                        val outputStream = java.io.FileOutputStream(file)
                        inputStream?.use { input ->
                            outputStream.use { output ->
                                input.copyTo(output)
                            }
                        }
                        android.net.Uri.fromFile(file).toString()
                    } catch (e: Exception) {
                        uriStr
                    }
                } else {
                    uriStr
                }
            }.joinToString(",")

            repository.completeDay(routineId, dayOffset, text, copiedUris)
        }
    }

    fun undoDay(routineId: Int, dayOffset: Int) {
        viewModelScope.launch {
            repository.undoDay(routineId, dayOffset)
        }
    }

    fun deleteRoutine(id: Int) {
        viewModelScope.launch {
            repository.deleteRoutine(id)
        }
    }

    fun toggleArchive(id: Int, isArchived: Boolean) {
        viewModelScope.launch {
            repository.toggleArchive(id, isArchived)
        }
    }

    fun updateRoutineName(id: Int, newName: String) {
        viewModelScope.launch {
            repository.updateRoutineName(id, newName)
        }
    }
    
    // Calculates the day offset for a given routine based on the current date
    fun getCurrentDayOffset(routine: Routine): Int {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        
        val start = Calendar.getInstance().apply {
            timeInMillis = routine.startDateMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        
        val diffMillis = today - start
        val diffDays = (diffMillis / (1000 * 60 * 60 * 24)).toInt()
        
        return if (diffDays < 0) -1 else diffDays
    }
}
