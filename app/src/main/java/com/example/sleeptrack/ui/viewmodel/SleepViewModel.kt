package com.example.sleeptrack.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sleeptrack.data.AppDatabase
import com.example.sleeptrack.data.ProfileEntity
import com.example.sleeptrack.data.SleepRecordEntity
import com.example.sleeptrack.data.SleepRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SleepViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository: SleepRepository

    init {
        val db = AppDatabase.getInstance(application)
        repository = SleepRepository(
            profileDao = db.profileDao(),
            sleepRecordDao = db.sleepRecordDao()
        )
    }

    private val _currentProfileId = MutableStateFlow(1L)
    val currentProfileId: StateFlow<Long> = _currentProfileId.asStateFlow()

    val allRecords: StateFlow<List<SleepRecordEntity>> =
        repository.getAllRecords(1L)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    val openRecord: StateFlow<SleepRecordEntity?> =
        repository.observeOpenRecord(1L)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )

    val profile: StateFlow<ProfileEntity?> =
        repository.observeProfileById(1L)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )

    val totalCount: StateFlow<Int> =
        repository.getTotalCount(1L)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = 0
            )

    val averageDuration: StateFlow<Double?> =
        repository.getAverageDuration(1L)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )

    fun insertRecord(record: SleepRecordEntity, onComplete: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.insertRecord(record)
            onComplete(id)
        }
    }

    fun updateRecord(record: SleepRecordEntity, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.updateRecord(record)
            onComplete()
        }
    }

    fun deleteRecord(record: SleepRecordEntity, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteRecord(record)
            onComplete()
        }
    }

    suspend fun getRecordById(id: Long): SleepRecordEntity? {
        return repository.getRecordById(id)
    }

    fun setProfileId(profileId: Long) {
        _currentProfileId.value = profileId
    }
}
