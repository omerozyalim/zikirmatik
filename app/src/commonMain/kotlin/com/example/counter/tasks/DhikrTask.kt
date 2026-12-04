package com.example.counter.tasks

import com.example.counter.platform.dateOfEpochDay
import com.example.counter.platform.daysBetween
import com.example.counter.platform.firstDayOfNextMonth
import com.example.counter.platform.mondayOf
import com.example.counter.platform.today
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

/** Görevin tekrar periyodu. Haftalık/aylık hedefler o dönem içindeki TOPLAM adettir. */
enum class TaskPeriod { DAILY, WEEKLY, MONTHLY }

/**
 * Kullanıcının kendi oluşturduğu zikir görevi.
 *
 * - [presetId] doluysa hazır listedeki bir zikirdir, değilse [customName] kullanılır.
 * - [durationPeriods] null ise görev süresizdir (kullanıcı bitirene dek sürer).
 * - [progress]: dönem sırası (0 = ilk gün/hafta/ay) -> o dönemde çekilen adet.
 * - [reminderMinutes]: günün dakikası (ör. 21:00 = 1260). null = hatırlatma yok.
 */
data class DhikrTask(
    val id: String,
    val presetId: String?,
    val customName: String?,
    val target: Int,
    val period: TaskPeriod,
    val durationPeriods: Int?,
    val startEpochDay: Long,
    val reminderMinutes: Int?,
    val progress: Map<Int, Int> = emptyMap(),
    val endedManually: Boolean = false,
    /** Bir gruba bağlı görevse grubun kimliği (görev ayarlarını grup belirler). */
    val groupId: String? = null,
    /** Grubun içindeki zikrin kimliği (eski tek zikirli gruplarda null = ana zikir). */
    val groupTaskId: String? = null,
    /**
     * Grup hatmi: toplam sayı üyelere bölüştürülür, bu görevin hedefi kişinin payıdır.
     * Dönem yoktur (tek sefer); [durationPeriods] burada gün cinsinden hedef süredir.
     */
    val hatim: Boolean = false,
    /** Uygulanan dağıtım turu (yönetici yeniden dağıtınca artar). */
    val hatimRound: Int? = null,
    /** Bu tur başladığında okunmuş olan adet; hedef = hatimBase + pay. */
    val hatimBase: Int = 0,
    /** Sonradan (kaza olarak) tamamlanan dönemler: takvimde "sonradan" diye gösterilir. */
    val lateDone: Set<Int> = emptySet()
) {
    /** Verilen günün düştüğü dönem (gün/hafta/ay) sırası. */
    fun periodIndexOf(date: LocalDate): Int = periodIndex(date)

    /** Görevin, verilen tarihte geçerli olup olmadığı (başlamış ve süresi dolmamış). */
    fun coversDate(date: LocalDate): Boolean {
        if (hatim || date < startDate) return false
        val idx = periodIndex(date)
        if (durationPeriods != null && idx >= durationPeriods) return false
        // Elle bitirilen görevde, son kayıtlı dönemden sonrası gösterilmez
        if (endedManually) {
            val last = progress.keys.maxOrNull() ?: return false
            if (idx > last) return false
        }
        return true
    }
    val startDate: LocalDate get() = dateOfEpochDay(startEpochDay)

    /** Bugünün kaçıncı dönem olduğu (0'dan başlar). */
    fun periodIndex(date: LocalDate = today()): Int {
        if (hatim) return 0
        val start = startDate
        return when (period) {
            TaskPeriod.DAILY -> daysBetween(start, date)
            TaskPeriod.WEEKLY -> daysBetween(start.mondayOf(), date.mondayOf()) / 7
            TaskPeriod.MONTHLY -> ((date.year - start.year) * 12 + (date.monthNumber - start.monthNumber))
        }
    }

    /** Süresi dolmuş mu? (Süresiz görevler hiç dolmaz.) */
    fun isExpired(date: LocalDate = today()): Boolean =
        !hatim && durationPeriods != null && periodIndex(date) >= durationPeriods

    /** Hatimde hedef süreye kalan gün (bugün dahil); süre yoksa null. */
    fun hatimDaysLeft(date: LocalDate = today()): Int? {
        val days = durationPeriods ?: return null
        return (days - daysBetween(startDate, date)).coerceAtLeast(1)
    }

    /** Hatimde süreye yetişmek için günde okunması gereken (yukarı yuvarlanır). */
    fun hatimDailyNeed(date: LocalDate = today()): Int? {
        val left = hatimDaysLeft(date) ?: return null
        val remaining = currentRemaining(date)
        return (remaining + left - 1) / left
    }

    /** Hâlâ devam eden görev mi? */
    fun isActive(date: LocalDate = today()): Boolean = !endedManually && !isExpired(date)

    fun countAt(index: Int): Int = progress[index] ?: 0

    fun isCompletedAt(index: Int): Boolean = countAt(index) >= target

    /** Bu dönemde (bugün / bu hafta / bu ay) çekilen adet. */
    fun currentCount(date: LocalDate = today()): Int = countAt(periodIndex(date))

    fun currentRemaining(date: LocalDate = today()): Int =
        (target - currentCount(date)).coerceAtLeast(0)

    fun isCurrentCompleted(date: LocalDate = today()): Boolean = isCompletedAt(periodIndex(date))

    /**
     * Seri: aralıksız tamamlanan son dönem sayısı.
     * Bu dönem henüz bitmediyse seri bozulmuş sayılmaz; bir önceki dönemden geriye sayılır.
     */
    fun streak(date: LocalDate = today()): Int {
        if (hatim) return 0
        var i = periodIndex(date)
        if (durationPeriods != null) i = i.coerceAtMost(durationPeriods - 1)
        if (i < 0) return 0
        if (!isCompletedAt(i)) i -= 1
        var streak = 0
        while (i >= 0 && isCompletedAt(i)) {
            streak++
            i--
        }
        return streak
    }

    /** Bugüne kadar kaç dönem tamamlandı. */
    fun completedPeriodCount(): Int = progress.count { (index, count) -> index >= 0 && count >= target }

    /** Bitmiş görevlerde toplam dönem sayısı (özet için). */
    fun elapsedPeriods(date: LocalDate = today()): Int {
        if (hatim) return 1
        val elapsed = periodIndex(date) + 1
        return if (durationPeriods != null) elapsed.coerceAtMost(durationPeriods) else elapsed
    }

    /** Bu dönemin bitmesine kalan gün (bugün dahil). */
    fun daysLeftInPeriod(date: LocalDate = today()): Int = when (period) {
        TaskPeriod.DAILY -> 1
        TaskPeriod.WEEKLY -> daysBetween(date, date.mondayOf().plus(DatePeriod(days = 7)))
        TaskPeriod.MONTHLY -> daysBetween(date, date.firstDayOfNextMonth())
    }
}
