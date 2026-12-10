package com.example.sleeptrack

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.sleeptrack.data.AppDatabase
import com.example.sleeptrack.data.ProfileDao
import com.example.sleeptrack.data.ProfileEntity
import com.example.sleeptrack.data.SleepRecordDao
import com.example.sleeptrack.data.SleepRecordEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SleepRecordDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var profileDao: ProfileDao
    private lateinit var recordDao: SleepRecordDao
    private var profileId: Long = 0L

    @Before
    fun createDb() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        profileDao = db.profileDao()
        recordDao = db.sleepRecordDao()

        val salt = PinSecurity.generateSalt()
        profileId = profileDao.insert(
            ProfileEntity(
                nickname = "Titis",
                avatarId = 1,
                pinHash = PinSecurity.hashPin("1234", salt),
                salt = salt
            )
        )
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun insertReadUpdateAndDeleteRecord() = runBlocking {
        val insertedId = recordDao.insert(
            SleepRecordEntity(
                profileId = profileId,
                date = "2026-12-10",
                sleepStart = "23:00",
                wakeUp = "06:00",
                durationMinutes = 420,
                quality = "Baik",
                phoneUsage = false,
                reasons = "tenang",
                note = "Catatan awal",
                status = "DONE"
            )
        )

        val fetched = recordDao.getById(insertedId)
        assertNotNull(fetched)
        assertEquals("2026-12-10", fetched?.date)

        val updated = fetched!!.copy(quality = "Cukup", note = "Catatan diubah")
        recordDao.update(updated)
        assertEquals("Cukup", recordDao.getById(insertedId)?.quality)

        recordDao.delete(updated)
        assertNull(recordDao.getById(insertedId))
    }

    @Test(expected = SQLiteConstraintException::class)
    fun uniqueProfileDateConstraintRejectsDuplicate() = runBlocking {
        val record = SleepRecordEntity(
            profileId = profileId,
            date = "2026-12-10",
            sleepStart = "22:30",
            wakeUp = "06:00",
            durationMinutes = 450,
            quality = "Baik",
            status = "DONE"
        )
        recordDao.insert(record)
        recordDao.insert(record)
    }

    @Test
    fun filterAndSummaryQueriesReturnExpectedResults() = runBlocking {
        recordDao.insert(
            SleepRecordEntity(
                profileId = profileId,
                date = "2026-12-08",
                sleepStart = "22:00",
                wakeUp = "06:00",
                durationMinutes = 480,
                quality = "Baik",
                phoneUsage = false,
                status = "DONE"
            )
        )
        recordDao.insert(
            SleepRecordEntity(
                profileId = profileId,
                date = "2026-12-09",
                sleepStart = "00:30",
                wakeUp = "06:30",
                durationMinutes = 360,
                quality = "Cukup",
                phoneUsage = true,
                status = "DONE"
            )
        )

        assertEquals(2, recordDao.getTotalCount(profileId).first())
        assertEquals(420.0, recordDao.getAverageDuration(profileId).first() ?: 0.0, 0.1)
        assertEquals(1, recordDao.getPhoneUsageCount(profileId).first())

        val filtered = recordDao.getFilteredRecords(
            profileId = profileId,
            quality = "Baik",
            phoneUsage = false
        ).first()
        assertEquals(1, filtered.size)
        assertEquals("2026-12-08", filtered.first().date)
    }
}