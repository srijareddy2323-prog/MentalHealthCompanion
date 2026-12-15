package srijareddy.s3612607.mentalhealthcompanion.appdata

import srijareddy.s3612607.mentalhealthcompanion.MoodCheckIn


import kotlinx.coroutines.flow.Flow

class WellnessRepository(database: WellnessDatabase) {
    private val moodDao = database.moodDao()
    private val journalDao = database.journalDao()
    private val sessionDao = database.wellnessSessionDao()

    val moods: Flow<List<MoodEntity>> = moodDao.observeAll()
    val journalEntries: Flow<List<JournalEntity>> = journalDao.observeAll()
    val sessions: Flow<List<WellnessSessionEntity>> = sessionDao.observeAll()

    suspend fun saveMood(mood: MoodCheckIn) {
        moodDao.insert(
            MoodEntity(
                mood = mood.mood,
                emoji = mood.emoji,
                note = mood.note,
                timestampMillis = mood.timestampMillis
            )
        )
    }

    suspend fun saveJournalEntry(entry: JournalEntity) {
        if (entry.id == 0L) journalDao.insert(entry) else journalDao.update(entry)
    }

    suspend fun deleteJournalEntry(entry: JournalEntity) {
        journalDao.delete(entry)
    }

    suspend fun saveSession(
        type: String,
        title: String,
        durationSeconds: Int
    ) {
        sessionDao.insert(
            WellnessSessionEntity(
                type = type,
                title = title,
                durationSeconds = durationSeconds,
                completedAtMillis = System.currentTimeMillis()
            )
        )
    }
}