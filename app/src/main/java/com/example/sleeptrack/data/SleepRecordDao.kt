package com.example.sleeptrack.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SleepRecordDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(record: SleepRecordEntity): Long

    @Query("SELECT * FROM sleep_records WHERE profileId = :profileId ORDER BY date DESC, startedAt DESC")
    fun getAllByProfile(profileId: Long): Flow<List<SleepRecordEntity>>

    @Query("SELECT * FROM sleep_records WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SleepRecordEntity?

    @Query("SELECT * FROM sleep_records WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<SleepRecordEntity?>

    @Update
    suspend fun update(record: SleepRecordEntity)

    @Delete
    suspend fun delete(record: SleepRecordEntity)

    @Query("DELETE FROM sleep_records WHERE profileId = :profileId")
    suspend fun deleteAllByProfile(profileId: Long)

    @Query("SELECT * FROM sleep_records WHERE profileId = :profileId AND status = 'OPEN' ORDER BY startedAt DESC LIMIT 1")
    suspend fun getOpenRecord(profileId: Long): SleepRecordEntity?

    @Query("SELECT * FROM sleep_records WHERE profileId = :profileId AND status = 'OPEN' ORDER BY startedAt DESC LIMIT 1")
    fun observeOpenRecord(profileId: Long): Flow<SleepRecordEntity?>

    @Query(
        """
        SELECT * FROM sleep_records
        WHERE profileId = :profileId
          AND (:startDate IS NULL OR date >= :startDate)
          AND (:endDate IS NULL OR date <= :endDate)
          AND (:quality IS NULL OR quality = :quality)
          AND (:phoneUsage IS NULL OR phoneUsage = :phoneUsage)
        ORDER BY date DESC, startedAt DESC
        """
    )
    fun getFilteredRecords(
        profileId: Long,
        startDate: String? = null,
        endDate: String? = null,
        quality: String? = null,
        phoneUsage: Boolean? = null
    ): Flow<List<SleepRecordEntity>>

    @Query("SELECT COUNT(*) FROM sleep_records WHERE profileId = :profileId AND status = 'DONE'")
    fun getTotalCount(profileId: Long): Flow<Int>

    @Query("SELECT AVG(durationMinutes) FROM sleep_records WHERE profileId = :profileId AND status = 'DONE' AND durationMinutes IS NOT NULL")
    fun getAverageDuration(profileId: Long): Flow<Double?>

    @Query(
        """
        SELECT quality FROM sleep_records
        WHERE profileId = :profileId AND status = 'DONE' AND quality != ''
        GROUP BY quality
        ORDER BY COUNT(*) DESC,
            CASE quality
                WHEN 'Baik' THEN 1
                WHEN 'Cukup' THEN 2
                WHEN 'Buruk' THEN 3
                ELSE 4
            END ASC
        LIMIT 1
        """
    )
    fun getMostFrequentQuality(profileId: Long): Flow<String?>

    @Query("SELECT COUNT(*) FROM sleep_records WHERE profileId = :profileId AND status = 'DONE' AND phoneUsage = 1")
    fun getPhoneUsageCount(profileId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM sleep_records WHERE profileId = :profileId AND date = :date AND id != :excludeId")
    suspend fun countByDate(profileId: Long, date: String, excludeId: Long = 0L): Int

    @Query("DELETE FROM sleep_records")
    suspend fun deleteAll()
}