package com.reshme.nammapride.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.reshme.nammapride.data.AppDatabase
import com.reshme.nammapride.data.Batch
import com.reshme.nammapride.data.ClimateLog
import com.reshme.nammapride.logic.InstarStage
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).sericultureDao()

    val activeBatch: StateFlow<Batch?> = dao.getActiveBatch()
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    val allBatches: StateFlow<List<Batch>> = dao.getAllBatches()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun getLogsForBatch(batchId: Long): Flow<List<ClimateLog>> {
        return dao.getLogsForBatch(batchId)
    }

    fun startNewBatch(breed: String) {
        viewModelScope.launch {
            dao.insertBatch(Batch(breed = breed, startDate = System.currentTimeMillis()))
        }
    }

    fun addClimateLog(batchId: Long, temp: Float, hum: Float, stage: InstarStage) {
        viewModelScope.launch {
            dao.insertClimateLog(
                ClimateLog(
                    batchId = batchId,
                    timestamp = System.currentTimeMillis(),
                    temperature = temp,
                    humidity = hum,
                    instarStage = stage.name
                )
            )
        }
    }
}
