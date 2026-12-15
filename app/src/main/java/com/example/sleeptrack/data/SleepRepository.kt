package com.example.sleeptrack.data

import kotlinx.coroutines.flow.Flow

class SleepRepository(
    private val profileDao: ProfileDao,
    private val sleepRecordDao: SleepRecordDao
) {
    // --- Profile Operations ---
    suspend fun insertProfile(profile: ProfileEntity): Long = profileDao.insert(profile)

    suspend fun getProfileById(id: Long): ProfileEntity? = profileDao.getById(id)

    fun observeProfileById(id: Long): Flow<ProfileEntity?> = profileDao.observeById(id)

    fun getAllProfiles(): Flow<List<ProfileEntity>> = profileDao.getAll()

    suspend fun updateProfile(profile: ProfileEntity) = profileDao.update(profile)

    suspend fun deleteProfile(profile: ProfileEntity) = profileDao.delete(profile)

    suspend fun wipeEverything() {
        sleepRecordDao.deleteAll()
        profileDao.deleteAll()
    }

    // --- SleepRecord CRUD & Session Operations ---
    suspend fun insertRecord(record: SleepRecordEntity): Long = sleepRecordDao.insert(record)

    fun getAllRecords(profileId: Long): Flow<List<SleepRecordEntity>> =
        sleepRecordDao.getAllByProfile(profileId)

    suspend fun getRecordById(id: Long): SleepRecordEntity? = sleepRecordDao.getById(id)

    fun observeRecordById(id: Long): Flow<SleepRecordEntity?> = sleepRecordDao.observeById(id)

    suspend fun updateRecord(record: SleepRecordEntity) = sleepRecordDao.update(record)

    suspend fun deleteRecord(record: SleepRecordEntity) = sleepRecordDao.delete(record)

    suspend fun deleteAllRecords(profileId: Long) = sleepRecordDao.deleteAllByProfile(profileId)

    suspend fun getOpenRecord(profileId: Long): SleepRecordEntity? =
        sleepRecordDao.getOpenRecord(profileId)

    fun observeOpenRecord(profileId: Long): Flow<SleepRecordEntity?> =
        sleepRecordDao.observeOpenRecord(profileId)

    suspend fun isDateDuplicate(profileId: Long, date: String, excludeId: Long = 0L): Boolean =
        sleepRecordDao.countByDate(profileId, date, excludeId) > 0

    // --- Filter & Dashboard Summary Queries ---
    fun getFilteredRecords(
        profileId: Long,
        startDate: String? = null,
        endDate: String? = null,
        quality: String? = null,
        phoneUsage: Boolean? = null
    ): Flow<List<SleepRecordEntity>> = sleepRecordDao.getFilteredRecords(
        profileId = profileId,
        startDate = startDate,
        endDate = endDate,
        quality = quality,
        phoneUsage = phoneUsage
    )

    fun getTotalCount(profileId: Long): Flow<Int> = sleepRecordDao.getTotalCount(profileId)

    fun getAverageDuration(profileId: Long): Flow<Double?> =
        sleepRecordDao.getAverageDuration(profileId)

    fun getMostFrequentQuality(profileId: Long): Flow<String?> =
        sleepRecordDao.getMostFrequentQuality(profileId)

    fun getPhoneUsageCount(profileId: Long): Flow<Int> =
        sleepRecordDao.getPhoneUsageCount(profileId)
}