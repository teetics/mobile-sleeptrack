package com.example.sleeptrack.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sleeptrack.PinSecurity
import com.example.sleeptrack.SleepInsightReport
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
import kotlinx.coroutines.flow.map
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

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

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

    val insightReport: StateFlow<SleepInsightReport> =
        allRecords.map { records ->
            SleepInsightsEngine.analyze(records)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SleepInsightsEngine.analyze(emptyList())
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

    fun startGoodNightRitual(onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (_isSubmitting.value) return
        val profileId = _activeProfileId.value
        if (profileId <= 0L) {
            onError("Profil aktif tidak ditemukan.")
            return
        }

        viewModelScope.launch {
            _isSubmitting.value = true
            try {
                val existingOpen = repository.getOpenRecord(profileId)
                if (existingOpen != null) {
                    onSuccess()
                } else {
                    val nowMillis = System.currentTimeMillis()
                    val today = com.example.sleeptrack.todayDateString(nowMillis)
                    val currentTime = java.text.SimpleDateFormat("HH:mm", java.util.Locale.US).format(java.util.Date(nowMillis))

                    val record = SleepRecordEntity(
                        profileId = profileId,
                        date = today,
                        sleepStart = currentTime,
                        wakeUp = null,
                        durationMinutes = null,
                        quality = "Baik",
                        phoneUsage = false,
                        reasons = "",
                        note = "",
                        status = "OPEN",
                        startedAt = nowMillis
                    )
                    repository.insertRecord(record)
                    onSuccess()
                }
            } catch (e: Exception) {
                onError(e.message ?: "Gagal memulai ritual malam.")
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    fun isOver16Hours(record: SleepRecordEntity?): Boolean {
        if (record == null || record.status != "OPEN") return false
        val diffMillis = System.currentTimeMillis() - record.startedAt
        return diffMillis > 16L * 3600L * 1000L
    }

    fun completeGoodMorningRitual(
        wakeUp: String,
        quality: String,
        reasons: List<String>,
        phoneUsage: Boolean,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (_isSubmitting.value) return
        val profileId = _activeProfileId.value
        if (profileId <= 0L) {
            onError("Profil aktif tidak ditemukan.")
            return
        }

        viewModelScope.launch {
            _isSubmitting.value = true
            try {
                val openRec = repository.getOpenRecord(profileId)
                if (openRec == null) {
                    onError("Tidak ada sesi tidur aktif (OPEN).")
                    return@launch
                }

                val duration = com.example.sleeptrack.calculateSleepDuration(openRec.sleepStart, wakeUp)
                if (duration == null) {
                    onError("Waktu tidur atau bangun tidak valid.")
                    return@launch
                }
                if (duration !in 60..960) {
                    onError("Durasi tidur harus antara 1 jam sampai 16 jam.")
                    return@launch
                }

                val updated = openRec.copy(
                    wakeUp = wakeUp,
                    durationMinutes = duration,
                    quality = quality,
                    reasons = reasons.joinToString(","),
                    phoneUsage = phoneUsage,
                    status = "DONE"
                )

                repository.updateRecord(updated)
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Gagal menyelesaikan ritual pagi.")
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    fun saveCatchUpRecord(
        date: String,
        sleepStart: String,
        wakeUp: String,
        quality: String,
        reasons: List<String>,
        phoneUsage: Boolean,
        note: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (_isSubmitting.value) return
        val profileId = _activeProfileId.value
        if (profileId <= 0L) {
            onError("Profil aktif tidak ditemukan.")
            return
        }

        viewModelScope.launch {
            _isSubmitting.value = true
            try {
                val isDup = repository.isDateDuplicate(profileId, date)
                val valErr = com.example.sleeptrack.validateSleepRecord(
                    date = date,
                    sleepStart = sleepStart,
                    wakeUp = wakeUp,
                    quality = quality,
                    note = note,
                    reasons = reasons,
                    isDuplicateDate = isDup
                )
                if (valErr != null) {
                    onError(valErr)
                    return@launch
                }

                val duration = com.example.sleeptrack.calculateSleepDuration(sleepStart, wakeUp) ?: 480
                val record = SleepRecordEntity(
                    profileId = profileId,
                    date = date.trim(),
                    sleepStart = sleepStart,
                    wakeUp = wakeUp,
                    durationMinutes = duration,
                    quality = quality,
                    phoneUsage = phoneUsage,
                    reasons = reasons.joinToString(","),
                    note = note.trim(),
                    status = "DONE",
                    startedAt = System.currentTimeMillis()
                )

                repository.insertRecord(record)
                onSuccess()
            } catch (e: android.database.sqlite.SQLiteConstraintException) {
                onError("Catatan untuk tanggal ini sudah ada.")
            } catch (e: Exception) {
                onError(e.message ?: "Gagal menyimpan isi susulan.")
            } finally {
                _isSubmitting.value = false
            }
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

    fun updateProfileInfo(
        nickname: String,
        avatarId: Int,
        targetBedtime: String,
        targetWake: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val nameErr = validateNickname(nickname)
        if (nameErr != null) {
            onError(nameErr)
            return
        }
        val currentProfile = profile.value
        if (currentProfile == null) {
            onError("Profil aktif tidak ditemukan.")
            return
        }

        viewModelScope.launch {
            try {
                val updated = currentProfile.copy(
                    nickname = nickname.trim(),
                    avatarId = avatarId,
                    targetBedtime = targetBedtime,
                    targetWake = targetWake
                )
                repository.updateProfile(updated)
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Gagal memperbarui profil.")
            }
        }
    }

    fun changeProfilePin(
        oldPin: String,
        newPin: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val currentProfile = profile.value
        if (currentProfile == null) {
            onError("Profil aktif tidak ditemukan.")
            return
        }

        if (!PinSecurity.verifyPin(oldPin, currentProfile.salt, currentProfile.pinHash)) {
            onError("PIN lama tidak sesuai")
            return
        }

        if (!PinSecurity.isValidPinFormat(newPin)) {
            onError("PIN baru harus terdiri dari 4 digit angka.")
            return
        }

        viewModelScope.launch {
            try {
                val newSalt = PinSecurity.generateSalt()
                val newHash = PinSecurity.hashPin(newPin, newSalt)
                val updated = currentProfile.copy(
                    salt = newSalt,
                    pinHash = newHash
                )
                repository.updateProfile(updated)
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Gagal mengubah PIN.")
            }
        }
    }

    fun seedDemoData(onSuccess: () -> Unit, onError: (String) -> Unit) {
        val profileId = _activeProfileId.value
        if (profileId <= 0L) {
            onError("Profil aktif tidak ditemukan.")
            return
        }

        viewModelScope.launch {
            try {
                com.example.sleeptrack.data.DemoData.seed(repository, profileId)
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Gagal mengisi data demo.")
            }
        }
    }

    fun logout(onComplete: () -> Unit) {
        sessionManager.clearSession()
        _activeProfileId.value = -1L
        onComplete()
    }

    fun wipeAllData(onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.wipeEverything()
            sessionManager.clearSession()
            _activeProfileId.value = -1L
            onComplete()
        }
    }
}
