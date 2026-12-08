package app.caregotchi.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

/** The language the app speaks right now (set from the activity's locale). */
object Lang { @Volatile var ru = false; @Volatile var cs = true }

/** How Russian words agree with the user: «благодарен» or «благодарна». */
object Gender { @Volatile var fem = false }

private val MARK = Regex("""\{([^{}|]*)\|([^{}|]*)\}""")
/** Picks the masculine or feminine form in «{благодарен|благодарна}» marks. */
fun g(s: String): String = if ('{' !in s) s else MARK.replace(s) { if (Gender.fem) it.groupValues[2] else it.groupValues[1] }

private val CZ = mapOf(
    "a day off" to "den volna", "off" to "volno", "pill" to "tableta", "pills" to "tablety",
    "today" to "dnes", "yesterday" to "včera", "h" to "h", "min" to "min", "s" to "s",
    "Feeling better?" to "Je ti už lépe?", "I feel bad" to "Není mi dobře",
    "Water" to "Voda", "Medicine" to "Léky", "Food" to "Jídlo", "Sleep" to "Spánek",
    "Move" to "Pohyb", "Movement" to "Pohyb", "Taken" to "Užito", "Done" to "Hotovo",
    "Cancel" to "Zrušit", "Save" to "Uložit", "Delete" to "Smazat", "Edit" to "Upravit",
    "Back" to "Zpět", "Close" to "Zavřít", "Settings" to "Nastavení", "Diary" to "Deník",
    "Home" to "Domů", "Shop" to "Obchod", "Pets" to "Mazlíčci", "Statistics" to "Statistiky",
    "Report" to "Zpráva", "Today" to "Dnes", "Yesterday" to "Včera", "Morning" to "Ráno",
    "Evening" to "Večer", "Breakfast" to "Snídaně", "Lunch" to "Oběd", "Dinner" to "Večeře",
    "Water" to "Voda", "Coffee" to "Káva", "Tea" to "Čaj", "Walk" to "Procházka",
    "Exercise" to "Cvičení", "Sleep well" to "Dobře se vyspi", "No data" to "Zatím žádné údaje",
    "Every day" to "Každý den", "Never" to "Nikdy", "Weekly" to "Týdně",
    "January" to "leden", "February" to "únor", "March" to "březen", "April" to "duben",
    "May" to "květen", "June" to "červen", "July" to "červenec", "August" to "srpen",
    "September" to "září", "October" to "říjen", "November" to "listopad", "December" to "prosinec"
)
fun tr(ru: String, en: String) = if (Lang.cs) g(CZ[en] ?: en) else if (Lang.ru) g(ru) else en

fun plural(n: Long, one: String, few: String, many: String): String {
    val a = abs(n) % 100; val b = a % 10
    return if (a in 11..14) many else when (b) { 1L -> one; 2L, 3L, 4L -> few; else -> many }
}

/** Halves of a pill as a number: «½», «1», «1½», «2». */
fun halves(h: Int): String = (if (h >= 2 || h == 0) "${h / 2}" else "") + (if (h % 2 == 1) "½" else "")

/** «½ таблетки», «1 таблетка», «2 таблетки» / «½ pill», «2 pills»; a day off is «перерыв». */
fun pills(h: Int): String = when {
    h <= 0 -> tr("перерыв", "a day off")
    h % 2 == 1 -> tr("${halves(h)} таблетки", "${halves(h)} pill" + if (h > 1) "s" else "")
    else -> count(h / 2, "таблетка", "таблетки", "таблеток", "pill", "pills")
}

/** What a dose of [m] on [day] is, for a reminder or a list: empty for the plain one pill every day. */
fun doseNote(m: app.caregotchi.data.Med, day: Long): String =
    if (m.pattern.isBlank() && m.perDose == 2) "" else pills(m.halvesOn(day))

/** The cycle of doses as «1 · 1 · ½». */
fun cycleText(m: app.caregotchi.data.Med): String = m.patternList().joinToString(" · ") { if (it == 0) tr("перерыв", "off") else halves(it) }

/** «3 тренировки» / «3 workouts». */
fun count(n: Int, ru1: String, ru2: String, ru5: String, en1: String, enN: String) =
    if (Lang.cs) "${fmt(n.toLong())} ${when { n == 1 -> (CZ[en1] ?: en1); n in 2..4 -> (CZ[enN] ?: enN); else -> (CZ[enN] ?: enN) }}" else if (Lang.ru) "${fmt(n.toLong())} ${plural(n.toLong(), ru1, ru2, ru5)}" else "${fmt(n.toLong())} ${if (n == 1) en1 else enN}"

/** 12 345 with a thin space in Russian, 12,345 in English. */
fun fmt(n: Long): String {
    val s = abs(n).toString().reversed().chunked(3).joinToString(if (Lang.ru || Lang.cs) " " else ",").reversed()
    return if (n < 0) "−$s" else s
}
fun fmt(n: Int) = fmt(n.toLong())

/** One decimal at most, the decimal comma in Russian. */
fun fmt1(v: Double): String {
    val r = (v * 10).roundToLong()
    val s = if (r % 10 == 0L) fmt(r / 10) else fmt(r / 10) + (if (Lang.ru || Lang.cs) "," else ".") + abs(r % 10)
    return if (v < 0 && r / 10 == 0L && r != 0L) "−$s" else s
}
fun fmt2(v: Double): String { val r = (v * 100).roundToLong(); return if (r % 100 == 0L) fmt(r / 100) else String.format(if (Lang.cs) Locale.forLanguageTag("cs-CZ") else if (Lang.ru) Locale.forLanguageTag("ru") else Locale.UK, "%.2f", v).trimEnd('0') }

fun dur(sec: Int): String {
    val h = sec / 3600; val m = sec % 3600 / 60; val s = sec % 60
    return when {
        h > 0 -> tr("$h ч ${m} мин", "$h h ${m} min")
        m > 0 && s > 0 && m < 10 -> "$m:${s.toString().padStart(2, '0')}"
        m > 0 -> tr("$m мин", "$m min")
        else -> tr("$s с", "$s s")
    }
}
fun clock(sec: Int): String { val m = sec / 60; val s = sec % 60; return if (m >= 60) "${m / 60}:${(m % 60).toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}" else "$m:${s.toString().padStart(2, '0')}" }
fun hours(sec: Long): String = if (sec >= 3600 * 10) tr("${fmt(sec / 3600)} ч", "${fmt(sec / 3600)} h") else tr("${fmt1(sec / 3600.0)} ч", "${fmt1(sec / 3600.0)} h")

private val ruLoc = Locale.forLanguageTag("ru")
val loc: Locale get() = if (Lang.cs) Locale.forLanguageTag("cs-CZ") else if (Lang.ru) ruLoc else Locale.UK
val zone: ZoneId get() = ZoneId.systemDefault()
fun dayOf(ms: Long): Long = Instant.ofEpochMilli(ms).atZone(zone).toLocalDate().toEpochDay()
fun hourOf(ms: Long): Int = Instant.ofEpochMilli(ms).atZone(zone).hour
fun today(): Long = LocalDate.now().toEpochDay()
fun fmtDay(day: Long): String = LocalDate.ofEpochDay(day).format(DateTimeFormatter.ofPattern("d MMMM", loc))
fun fmtDayShort(day: Long): String = LocalDate.ofEpochDay(day).format(DateTimeFormatter.ofPattern(if (Lang.ru) "d MMM" else "d MMM", loc)).trimEnd('.')
fun fmtDayYear(day: Long): String {
    val d = LocalDate.ofEpochDay(day)
    return if (d.year == LocalDate.now().year) fmtDay(day) else d.format(DateTimeFormatter.ofPattern("d MMMM yyyy", loc))
}
fun weekday(day: Long): String = LocalDate.ofEpochDay(day).format(DateTimeFormatter.ofPattern("EEEE", loc))
fun relDay(day: Long): String = when (today() - day) { 0L -> tr("сегодня", "today"); 1L -> tr("вчера", "yesterday"); else -> fmtDayYear(day) }
fun monthName(m: Int, nominative: Boolean = true): String =
    if (Lang.cs) MONTHS_CS[m - 1] else if (Lang.ru) (if (nominative) MONTHS_RU else MONTHS_RU_GEN)[m - 1] else MONTHS_EN[m - 1]
fun monthShort(m: Int): String = if (Lang.cs) MONTHS_CS_SHORT[m - 1] else if (Lang.ru) MONTHS_RU_SHORT[m - 1] else MONTHS_EN[m - 1].take(3)
fun dayShort(i: Int): String = if (Lang.cs || Lang.ru) listOf("po", "út", "st", "čt", "pá", "so", "ne")[i] else listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")[i]

private val MONTHS_RU = listOf("январь", "февраль", "март", "апрель", "май", "июнь", "июль", "август", "сентябрь", "октябрь", "ноябрь", "декабрь")
private val MONTHS_RU_GEN = listOf("января", "февраля", "марта", "апреля", "мая", "июня", "июля", "августа", "сентября", "октября", "ноября", "декабря")
private val MONTHS_RU_SHORT = listOf("янв", "фев", "мар", "апр", "май", "июн", "июл", "авг", "сен", "окт", "ноя", "дек")
private val MONTHS_EN = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")\nprivate val MONTHS_CS = listOf("leden", "únor", "březen", "duben", "květen", "červen", "červenec", "srpen", "září", "říjen", "listopad", "prosinec")\nprivate val MONTHS_CS_SHORT = listOf("led", "úno", "bře", "dub", "kvě", "čvn", "čvc", "srp", "zář", "říj", "lis", "pro")

/** Monday of the week [day] falls in. */
fun weekStart(day: Long): Long = day - LocalDate.ofEpochDay(day).dayOfWeek.value + 1

/** FNV-1a: stable hashes for colours and the order of things. */
fun hash(s: String): Int { var x = -0x7ee3623b; for (c in s) { x = x xor c.code; x *= 16777619 }; return x }

/** A small seeded random (mulberry32), so made-up things look the same every time. */
class Rand(seed: Int) {
    private var a = seed
    fun next(): Float { a += 0x6D2B79F5; var t = (a xor (a ushr 15)) * (1 or a); t = (t + ((t xor (t ushr 7)) * (61 or t))) xor t; return ((t xor (t ushr 14)).toLong() and 0xffffffffL).toFloat() / 4294967296f }
    fun range(a: Float, b: Float) = a + (b - a) * next()
    fun int(n: Int) = (next() * n).toInt().coerceAtMost(n - 1)
}

fun String.cap() = replaceFirstChar { it.uppercase() }
