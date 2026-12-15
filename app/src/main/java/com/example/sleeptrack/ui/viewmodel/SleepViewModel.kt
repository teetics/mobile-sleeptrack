package com.example.sleeptrack.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sleeptrack.PinSecurity
import com.example.sleeptrack.SleepInsightsEngine
import com.example.sleeptrack.data.AppDatabase
import com.example.sleeptrack.data.ProfileEntity
import com.example.sleeptrack.data.SessionManager
import com.example.sleeptrack.data.SleepRecordEntity
import com.example.sleeptrack.data.SleepRepository
import com.example.sleeptrack.validateNickname
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SleepViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository: SleepRepository
    private val sessionManager: SessionManager

    init {
        val db = AppDatabase.getInstance(application)
        repository = SleepRepository(
            profileDao = db.profileDao(),
            sleepRecordDao = db.sleepRecordDao()
        )
        sessionManager = SessionManager(application)
    }

    private val _activeProfileId = MutableStateFlow<Long>(sessionManager.activeProfileId)
    val activeProfileId: StateFlow<Long> = _activeProfileId.asStateFlow()

    val allProfiles: StateFlow<List<ProfileEntity>?> =
        repository.getAllProfiles()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )

    @OptIn(ExperimentalCoroutinesApi::class)
    val profile: StateFlow<ProfileEntity?> =
        _activeProfileId.flatMapLatest { id ->
            if (id > 0L) repository.observeProfileById(id) else flowOf(null)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val allRecords: StateFlow<List<SleepRecordEntity>> =
        _activeProfileId.flatMapLatest { id ->
            if (id > 0L) repository.getAllRecords(id) else flowOf(emptyList())
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val openRecord: StateFlow<SleepRecordEntity?> =
        _activeProfileId.flatMapLatest { id ->
            if (id > 0L) repository.observeOpenRecord(id) else flowOf(null)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val totalCount: StateFlow<Int> =
        _activeProfileId.flatMapLatest { id ->
            if (id > 0L) repository.getTotalCount(id) else flowOf(0)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val averageDuration: StateFlow<Double?> =
        _activeProfileId.flatMapLatest { id ->
            if (id > 0L) repository.getAverageDuration(id) else flowOf(null)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun setActiveProfileId(profileId: Long) {
        sessionManager.activeProfileId = profileId
        _activeProfileId.value = profileId
    }

    suspend fun createProfile(
        nickname: String,
        avatarId: Int,
        pin: String,
        targetBedtime: String = "22:30",
        targetWake: String = "06:00",
        quizAnswers: List<String> = emptyList()
    ): Result<Long> {
        val nameError = validateNickname(nickname)
        if (nameError != null) return Result.failure(Exception(nameError))

        if (!PinSecurity.isValidPinFormat(pin)) {
            return Result.failure(Exception("PIN harus terdiri dari 4 digit angka."))
        }

        val salt = PinSecurity.generateSalt()
        val pinHash = PinSecurity.hashPin(pin, salt)
        val initialStyle = SleepInsightsEngine.initialStyleFromQuiz(quizAnswers)

        val newProfile = ProfileEntity(
            nickname = nickname.trim(),
            avatarId = avatarId,
            pinHash = pinHash,
            salt = salt,
            targetBedtime = targetBedtime,
            targetWake = targetWake,
            initialStyle = initialStyle,
            createdAt = System.currentTimeMillis()
        )

        return try {
            val id = repository.insertProfile(newProfile)
            setActiveProfileId(id)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginWithPin(profileId: Long, inputPin: String): Result<Unit> {
        val targetProfile = repository.getProfileById(profileId)
            ?: return Result.failure(Exception("Profil tidak ditemukan."))

        val isMatch = PinSecurity.verifyPin(inputPin, targetProfile.salt, targetProfile.pinHash)
        return if (isMatch) {
            setActiveProfileId(profileId)
            Result.success(Unit)
        } else {
            Result.failure(Exception("PIN yang kamu masukkan salah. Silakan coba lagi."))
        }
    }

    suspend fun saveSleepRecord(record: SleepRecordEntity): Result<Long> {
        val currentProfileId = _activeProfileId.value
        if (currentProfileId <= 0L) {
            return Result.failure(Exception("Profil aktif tidak ditemukan. Silakan login terlebih dahulu."))
        }

        val recordToSave = record.copy(
            profileId = currentProfileId,
            status = "DONE"
        )

        val isDuplicate = repository.isDateDuplicate(
            profileId = currentProfileId,
            date = recordToSave.date,
            excludeId = recordToSave.id
        )

        if (isDuplicate) {
            return Result.failure(Exception("Catatan untuk tanggal ini sudah ada."))
        }

        return try {
            if (recordToSave.id <= 0L) {
                val newId = repository.insertRecord(recordToSave)
                Result.success(newId)
            } else {
                repository.updateRecord(recordToSave)
                Result.success(recordToSave.id)
            }
        } catch (e: android.database.sqlite.SQLiteConstraintException) {
            Result.failure(Exception("Catatan untuk tanggal ini sudah ada."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun insertRecord(record: SleepRecordEntity, onComplete: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val currentId = _activeProfileId.value
            val recordToInsert = if (record.profileId <= 0L) record.copy(profileId = currentId) else record
            val id = repository.insertRecord(recordToInsert)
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

    fun observeRecordById(id: Long) = repository.observeRecordById(id)

    suspend fun getProfileById(id: Long): ProfileEntity? {
        return repository.getProfileById(id)
    }
}
