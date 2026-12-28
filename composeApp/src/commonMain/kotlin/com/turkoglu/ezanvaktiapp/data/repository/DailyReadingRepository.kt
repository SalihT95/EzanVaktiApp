package com.turkoglu.ezanvaktiapp.data.repository

import com.turkoglu.ezanvaktiapp.data.local.dao.DailyReadingDao
import com.turkoglu.ezanvaktiapp.data.local.entity.DailyReadingLogEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

data class WeekDayReadingDot(
    val shortLabel: String,
    val dateIso: String,
    val isCompleted: Boolean,
    val isToday: Boolean
)

data class ReadingConsistencySummary(
    val isTodayCompleted: Boolean = false,
    val consecutiveDays: Int = 0,
    val completedLast30Days: Int = 0,
    val currentWeekDots: List<WeekDayReadingDot> = emptyList()
)

class DailyReadingRepository(
    private val dailyReadingDao: DailyReadingDao
) {
    fun observeConsistency(): Flow<ReadingConsistencySummary> {
        return dailyReadingDao.observeRecentLogs().map { logs ->
            val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
            buildSummary(today, logs.map { it.dateIso }.toSet())
        }
    }

    suspend fun setTodayCompleted(tefsirId: Int, completed: Boolean) {
        val now = Clock.System.now()
        val todayIso = now.toLocalDateTime(TimeZone.currentSystemDefault()).date.toString()
        if (completed) {
            dailyReadingDao.upsertLog(
                DailyReadingLogEntity(
                    dateIso = todayIso,
                    tefsirId = tefsirId,
                    completedAtEpochMs = now.toEpochMilliseconds()
                )
            )
        } else {
            dailyReadingDao.deleteLog(todayIso)
        }
    }

    companion object {
        fun buildSummary(today: LocalDate, completedDates: Set<String>): ReadingConsistencySummary {
            val todayIso = today.toString()
            val isTodayDone = todayIso in completedDates

            // Count consecutive days ending today (or yesterday if today isn't completed yet)
            var streak = 0
            var cursor = if (isTodayDone) today else today.minus(DatePeriod(days = 1))
            while (cursor.toString() in completedDates) {
                streak++
                cursor = cursor.minus(DatePeriod(days = 1))
            }

            // Build Monday..Sunday dots for the current week
            val daysFromMonday = when (today.dayOfWeek) {
                DayOfWeek.MONDAY -> 0
                DayOfWeek.TUESDAY -> 1
                DayOfWeek.WEDNESDAY -> 2
                DayOfWeek.THURSDAY -> 3
                DayOfWeek.FRIDAY -> 4
                DayOfWeek.SATURDAY -> 5
                DayOfWeek.SUNDAY -> 6
                else -> 0
            }
            val monday = today.minus(DatePeriod(days = daysFromMonday))
            val labels = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")
            val weekDots = labels.mapIndexed { offset, label ->
                val date = monday.plus(DatePeriod(days = offset))
                val iso = date.toString()
                WeekDayReadingDot(
                    shortLabel = label,
                    dateIso = iso,
                    isCompleted = iso in completedDates,
                    isToday = date == today
                )
            }

            // Last 30 days count
            var last30 = 0
            for (i in 0 until 30) {
                if (today.minus(DatePeriod(days = i)).toString() in completedDates) {
                    last30++
                }
            }

            return ReadingConsistencySummary(
                isTodayCompleted = isTodayDone,
                consecutiveDays = streak,
                completedLast30Days = last30,
                currentWeekDots = weekDots
            )
        }
    }
}
