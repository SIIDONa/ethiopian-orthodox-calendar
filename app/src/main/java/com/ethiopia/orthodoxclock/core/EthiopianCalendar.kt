package com.ethiopia.orthodoxclock.core

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

data class EthDate(val year: Int, val month: Int, val day: Int)
data class GregDate(val year: Int, val month: Int, val day: Int)

data class City(val id: String, val name: String, val en: String, val lat: Double, val lon: Double)
data class WorldCity(val name: String, val en: String, val timeZoneId: String)

data class MovableFeast(
    val name: String,
    val en: String,
    val offset: Int,
    val isFast: Boolean,
    val jdn: Int,
    val eth: EthDate,
    val greg: GregDate
)

data class BahireHasab(
    val ethYear: Int,
    val ameteAlem: Int,
    val evangelist: String,
    val evangelistEn: String,
    val abekte: Int,
    val metqie: Int,
    val neneweJdn: Int,
    val abiyTsomStart: Int,
    val fasikaJdn: Int,
    val pentecostJdn: Int,
    val apostlesStart: Int,
    val movable: List<MovableFeast>
)

data class FastInfo(val name: String, val dayNum: Int? = null, val totalDays: Int? = null)

data class OrthodoxDayInfo(
    val eth: EthDate,
    val bh: BahireHasab,
    val weekdayIndex: Int, // 0 = Sunday .. 6 = Saturday
    val annualFeasts: List<String>,
    val fast: FastInfo?,
    val saintPrimary: String,
    val saintSecondary: String
)

data class NextFeast(val name: String, val en: String, val jdn: Int, val daysRemaining: Int)
data class FormattedTime(val h24: Int, val minute: Int, val ethHour: Int, val period: String)
data class SunTimes(val sunrise: FormattedTime, val sunset: FormattedTime)
data class AddisNow(
    val greg: GregDate,
    val hour24: Int,
    val minute: Int,
    val second: Int,
    val millis: Int
)

object EthiopianCalendar {
    const val ETH_EPOCH = 1723856

    val ETH_MONTHS = listOf(
        "መስከረም", "ጥቅምት", "ኅዳር", "ታኅሣሥ", "ጥር", "የካቲት",
        "መጋቢት", "ሚያዝያ", "ግንቦት", "ሰኔ", "ሐምሌ", "ነሐሴ", "ጳጉሜ"
    )
    val ETH_MONTHS_EN = listOf(
        "Meskerem", "Tikimt", "Hidar", "Tahsas", "Tir", "Yekatit",
        "Megabit", "Miazia", "Ginbot", "Sene", "Hamle", "Nehase", "Pagume"
    )
    val WEEKDAYS_AM = listOf("እሑድ", "ሰኞ", "ማክሰኞ", "ረቡዕ", "ሐሙስ", "ዓርብ", "ቅዳሜ")
    val WEEKDAYS_SHORT = listOf("እሑድ", "ሰኞ", "ማክ", "ረቡ", "ሐሙ", "ዓር", "ቅዳ")
    val WEEKDAYS_EN = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
    val GREG_MONTHS = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    val GREG_SHORT = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val EVANGELISTS = listOf("ዮሐንስ", "ማቴዎስ", "ማርቆስ", "ሉቃስ")
    val EVANGELISTS_EN = listOf("John", "Matthew", "Mark", "Luke")

    val ETH_CITIES = listOf(
        City("addis", "አዲስ አበባ", "Addis Ababa", 9.032, 38.7469),
        City("bahirdar", "ባሕር ዳር", "Bahir Dar", 11.5742, 37.3614),
        City("hawassa", "ሐዋሳ", "Hawassa", 7.0504, 38.4955),
        City("hosaena", "ሆሣዕና", "Hosaena", 7.5498, 37.8537),
        City("mekelle", "መቀሌ", "Mekelle", 13.4967, 39.4753),
        City("gondar", "ጎንደር", "Gondar", 12.6030, 37.4521),
        City("diredawa", "ድሬዳዋ", "Dire Dawa", 9.6009, 41.8501),
        City("jimma", "ጅማ", "Jimma", 7.6734, 36.8344),
        City("adama", "አዳማ", "Adama", 8.5400, 39.2675)
    )

    val WORLD_CITIES = listOf(
        WorldCity("አዲስ አበባ", "Addis Ababa", "Africa/Addis_Ababa"),
        WorldCity("ዋሽንግተን ዲሲ", "Washington DC", "America/New_York"),
        WorldCity("ለንደን", "London", "Europe/London"),
        WorldCity("ዱባይ", "Dubai", "Asia/Dubai"),
        WorldCity("ናይሮቢ", "Nairobi", "Africa/Nairobi"),
        WorldCity("ቶሮንቶ", "Toronto", "America/Toronto")
    )

    private val MONTHLY_SAINTS = mapOf(
        1 to ("ልደታ (እመቤታችን)" to "ቅዱስ ራጉኤል፣ ነቢዩ ኤልያስ"),
        2 to ("ታዴዎስ ሐዋርያ" to "አባ ጉባ"),
        3 to ("ባዕታ (ለማርያም)" to "ቅዱስ ፋኑኤል፣ ነአኩቶ ለአብ"),
        4 to ("ዮሐንስ ወልደ ነጐድጓድ" to "እንስሳት ዘመርከብ"),
        5 to ("አቡነ ገብረ መንፈስ ቅዱስ (አቦ)" to "ጴጥሮስ ወጳውሎስ"),
        6 to ("ኢየሱስ (ቁስቋም)" to "ቅድስት አርሴማ"),
        7 to ("ቅድስት ሥላሴ" to "አባ ጊዮርጊስ ዘጋሥጫ"),
        8 to ("ማቴዎስ ወንጌላዊ" to "አባ ኪሮስ፣ አባ ባኑዳ"),
        9 to ("ቶማስ ሐዋርያ" to "አብርሃም ወይስሐቅ ወያዕቆብ"),
        10 to ("መስቀለ ክርስቶስ" to "ቅዱስ መስቀል"),
        11 to ("ሐና ወኢያቄም" to "ቅዱስ ፋሲለደስ"),
        12 to ("ቅዱስ ሚካኤል" to "አባ ሳሙኤል ዘዋልድባ"),
        13 to ("እግዚአብሔር አብ" to "ቅዱስ ሩፋኤል"),
        14 to ("አቡነ አረጋዊ" to "ገብረ ክርስቶስ"),
        15 to ("ቂርቆስ ወኢየሉጣ" to "ሰማዕታት"),
        16 to ("ኪዳነ ምሕረት" to "ቅድስት ኤልሳቤጥ"),
        17 to ("ቅዱስ እስጢፋኖስ" to "አባ ገሪማ"),
        18 to ("አቡነ ኤዎስጣቴዎስ" to "ፊልጶስ ሐዋርያ"),
        19 to ("ቅዱስ ገብርኤል" to "ሊቀ መላእክት"),
        20 to ("ሕንጸተ ማርያም" to "አባ ሰላማ"),
        21 to ("ቅድስት ማርያም" to "እመቤታችን ድንግል ማርያም"),
        22 to ("ቅዱስ ዑራኤል" to "አባ ደቅስዮስ"),
        23 to ("ቅዱስ ጊዮርጊስ" to "ሰማዕት"),
        24 to ("አቡነ ተክለ ሃይማኖት" to "ሐዲስ ሐዋርያ"),
        25 to ("ቅዱስ መርቆሬዎስ" to "ሰማዕት"),
        26 to ("ዮሴፍ፣ ቶማስ" to "አቡነ ሀብተ ማርያም"),
        27 to ("መድኃኔዓለም" to "መድኅነ ዓለም"),
        28 to ("አማኑኤል" to "በዓለ እግዚአብሔር"),
        29 to ("በዓለ ወልድ" to "በዓለ እግዚአብሔር"),
        30 to ("ቅዱስ ማርቆስ" to "ወንጌላዊ")
    )

    private val GEEZ_ONES = listOf("", "፩", "፪", "፫", "፬", "፭", "፮", "፯", "፰", "፱")
    private val GEEZ_TENS = listOf("", "፲", "፳", "፴", "፵", "፶", "፷", "፸", "፹", "፺")
    private val bhCache = mutableMapOf<Int, BahireHasab>()

    fun mod(a: Int, b: Int): Int = ((a % b) + b) % b

    fun toGeez(num: Int): String {
        if (num == 0) return "0"
        if (num < 0) return "-" + toGeez(-num)
        if (num < 10) return GEEZ_ONES[num]
        if (num < 100) return GEEZ_TENS[num / 10] + GEEZ_ONES[num % 10]
        if (num < 10000) {
            val h = num / 100
            val r = num % 100
            val p = if (h == 1) "" else toGeez(h)
            return p + "፻" + if (r == 0) "" else toGeez(r)
        }
        val t = num / 10000
        val r = num % 10000
        val p = if (t == 1) "" else toGeez(t)
        return p + "፼" + if (r == 0) "" else toGeez(r)
    }

    fun fmtNum(n: Int, useGeez: Boolean, pad2: Boolean = false): String {
        if (useGeez) return toGeez(n)
        return if (pad2) n.toString().padStart(2, '0') else n.toString()
    }

    fun gregToJdn(y: Int, m: Int, d: Int): Int {
        val a = (14 - m) / 12
        val y2 = y + 4800 - a
        val m2 = m + 12 * a - 3
        return d + (153 * m2 + 2) / 5 + 365 * y2 + y2 / 4 - y2 / 100 + y2 / 400 - 32045
    }

    fun jdnToEth(jdn: Int): EthDate {
        val r = mod(jdn - ETH_EPOCH, 1461)
        val n = mod(r, 365) + 365 * (r / 1460)
        val year = 4 * ((jdn - ETH_EPOCH) / 1461) + (r / 365) - (r / 1460)
        return EthDate(year, n / 30 + 1, mod(n, 30) + 1)
    }

    fun ethToJdn(y: Int, m: Int, d: Int): Int =
        (ETH_EPOCH + 365) + 365 * (y - 1) + (y / 4) + 30 * (m - 1) + (d - 1)

    fun jdnToGreg(jdn: Int): GregDate {
        var l = jdn + 68569
        val n = (4 * l) / 146097
        l -= (146097 * n + 3) / 4
        val i = (4000 * (l + 1)) / 1461001
        l = l - (1461 * i) / 4 + 31
        val j = (80 * l) / 2447
        val d = l - (2447 * j) / 80
        l = j / 11
        val m = j + 2 - 12 * l
        val y = 100 * (n - 49) + i + l
        return GregDate(y, m, d)
    }

    fun ethMonthDays(year: Int, month: Int): Int =
        if (month < 13) 30 else if (mod(year, 4) == 3) 6 else 5

    fun weekdayFromJdn(jdn: Int): Int = mod(jdn + 1, 7)

    fun getEthHour12(h24: Int): Int = ((h24 + 6) % 12).let { if (it == 0) 12 else it }

    fun getEthPeriod(h24: Int): String = when {
        h24 in 6..11 -> "ጠዋት"
        h24 in 12..14 -> "ቀን"
        h24 in 15..17 -> "ከሰዓት"
        h24 in 18..23 -> "ማታ"
        else -> "ሌሊት"
    }

    fun getAddisNow(): AddisNow {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Africa/Addis_Ababa"))
        return AddisNow(
            greg = GregDate(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH)),
            hour24 = cal.get(Calendar.HOUR_OF_DAY),
            minute = cal.get(Calendar.MINUTE),
            second = cal.get(Calendar.SECOND),
            millis = cal.get(Calendar.MILLISECOND)
        )
    }

    fun getBahireHasab(ethYear: Int): BahireHasab {
        bhCache[ethYear]?.let { return it }
        val aa = ethYear + 5500
        val evIdx = mod(aa, 4)
        val medeb = mod(aa, 19)
        val wenber = if (medeb == 0) 18 else medeb - 1
        val abekte = mod(wenber * 11, 30)
        var metqie = mod(wenber * 19, 30)
        if (metqie == 0) metqie = 30
        val metqieMonth = if (metqie > 14) 1 else 2
        val metqieWd = weekdayFromJdn(ethToJdn(ethYear, metqieMonth, metqie))
        val tewsak = when (metqieWd) {
            0 -> 7; 1 -> 6; 2 -> 5; 3 -> 4; 4 -> 3; 5 -> 2; else -> 8
        }
        val mebaja = metqie + tewsak
        val nMonth = if (metqieMonth == 1) (if (mebaja > 30) 6 else 5) else 6
        val nDay = if (metqieMonth == 1 && mebaja > 30) mebaja - 30 else mebaja
        val nJdn = ethToJdn(ethYear, nMonth, nDay)

        val defs = listOf(
            Triple("ጾመ ነነዌ", "Fast of Nineveh", 0 to true),
            Triple("ዐቢይ ጾም (ሁዳዴ)", "Great Lent", 14 to true),
            Triple("ደብረ ዘይት", "Debre Zeit", 41 to false),
            Triple("ሆሣዕና", "Palm Sunday", 62 to false),
            Triple("ስቅለት", "Good Friday", 67 to false),
            Triple("ትንሣኤ (ፋሲካ)", "Easter / Fasika", 69 to false),
            Triple("ርክበ ካህናት", "Rikbe Kahnat", 93 to false),
            Triple("ዕርገት", "Ascension", 108 to false),
            Triple("ጰራቅሊጦስ", "Pentecost", 118 to false),
            Triple("ጾመ ሐዋርያት", "Apostles' Fast", 119 to true),
            Triple("ጾመ ድኅነት", "Fast of Salvation", 121 to true)
        )
        val movable = defs.map { (name, en, pair) ->
            val j = nJdn + pair.first
            MovableFeast(name, en, pair.first, pair.second, j, jdnToEth(j), jdnToGreg(j))
        }
        return BahireHasab(
            ethYear = ethYear,
            ameteAlem = aa,
            evangelist = EVANGELISTS[evIdx],
            evangelistEn = EVANGELISTS_EN[evIdx],
            abekte = abekte,
            metqie = metqie,
            neneweJdn = nJdn,
            abiyTsomStart = nJdn + 14,
            fasikaJdn = nJdn + 69,
            pentecostJdn = nJdn + 118,
            apostlesStart = nJdn + 119,
            movable = movable
        ).also { bhCache[ethYear] = it }
    }

    data class FixedFeast(val month: Int, val day: Int, val name: String, val en: String)

    fun getFixedAnnualFeasts(ethYear: Int): List<FixedFeast> {
        val gennaDay = if (mod(ethYear, 4) == 0) 28 else 29
        return listOf(
            FixedFeast(1, 1, "እንቁጣጣሽ (አዲስ ዓመት)", "Enkutatash"),
            FixedFeast(1, 17, "መስቀል", "Meskel"),
            FixedFeast(4, gennaDay, "ገና (ልደት)", "Genna"),
            FixedFeast(5, 10, "ከተራ (ጾመ ገሃድ)", "Ketera"),
            FixedFeast(5, 11, "ጥምቀት", "Timkat"),
            FixedFeast(5, 12, "ቃና ዘገሊላ", "Kana Zegelila"),
            FixedFeast(6, 23, "የአድዋ ድል", "Adwa Victory"),
            FixedFeast(8, 23, "የሠራተኞች ቀን", "Workers' Day"),
            FixedFeast(8, 27, "የአርበኞች ቀን", "Patriots' Day"),
            FixedFeast(12, 13, "ደብረ ታቦር (ቡሄ)", "Buhe"),
            FixedFeast(12, 16, "ፍልሰታ", "Filseta")
        )
    }

    fun getDayOrthodoxInfo(jdn: Int, showEnglish: Boolean = false): OrthodoxDayInfo {
        val eth = jdnToEth(jdn)
        val bh = getBahireHasab(eth.year)
        val wd = weekdayFromJdn(jdn)
        val fixed = getFixedAnnualFeasts(eth.year).firstOrNull { it.month == eth.month && it.day == eth.day }
        val movable = bh.movable.firstOrNull { it.jdn == jdn }
        val feasts = mutableListOf<String>()
        if (fixed != null) feasts += if (showEnglish) "${fixed.name} (${fixed.en})" else fixed.name
        if (movable != null && !movable.isFast) feasts += if (showEnglish) "${movable.name} (${movable.en})" else movable.name

        val gennaJdn = ethToJdn(eth.year, 4, if (mod(eth.year, 4) == 0) 28 else 29)
        val timkatJdn = ethToJdn(eth.year, 5, 11)
        val nebiyatStart = ethToJdn(eth.year, 3, 15)
        val apostlesEnd = ethToJdn(eth.year, 11, 4)
        val filsetaStart = ethToJdn(eth.year, 12, 1)
        val filsetaEnd = ethToJdn(eth.year, 12, 15)
        val inBealeHamsa = jdn in bh.fasikaJdn..bh.pentecostJdn

        val fast = when {
            jdn in bh.neneweJdn..(bh.neneweJdn + 2) -> FastInfo("ጾመ ነነዌ", jdn - bh.neneweJdn + 1, 3)
            jdn >= bh.abiyTsomStart && jdn < bh.fasikaJdn -> FastInfo("ዐቢይ ጾም (ሁዳዴ)", jdn - bh.abiyTsomStart + 1, 55)
            jdn == gennaJdn - 1 || jdn == timkatJdn - 1 -> FastInfo("ጾመ ገሃድ", 1, 1)
            jdn >= nebiyatStart && jdn < gennaJdn -> FastInfo("ጾመ ነቢያት (ገና)", jdn - nebiyatStart + 1, gennaJdn - nebiyatStart)
            jdn in bh.apostlesStart..apostlesEnd -> FastInfo("ጾመ ሐዋርያት (ሰኔ)", jdn - bh.apostlesStart + 1, apostlesEnd - bh.apostlesStart + 1)
            jdn in filsetaStart..filsetaEnd -> FastInfo("ጾመ ፍልሰታ", jdn - filsetaStart + 1, 15)
            !inBealeHamsa && jdn != gennaJdn && jdn != timkatJdn && (wd == 3 || wd == 5) ->
                FastInfo(if (wd == 3) "የረቡዕ ጾም" else "የዓርብ ጾም")
            else -> null
        }

        val saint = if (eth.month <= 12) {
            MONTHLY_SAINTS[eth.day] ?: ("—" to "")
        } else {
            "ጳጉሜ (ሩፋኤል)" to "የ13ኛው ወር መታሰቢያ"
        }
        return OrthodoxDayInfo(eth, bh, wd, feasts, fast, saint.first, saint.second)
    }

    fun getNextMajorFeast(todayJdn: Int): NextFeast? {
        val eth = jdnToEth(todayJdn)
        var best: NextFeast? = null
        for (y in listOf(eth.year, eth.year + 1)) {
            getFixedAnnualFeasts(y).forEach { f ->
                val j = ethToJdn(y, f.month, f.day)
                val diff = j - todayJdn
                if (diff >= 0 && (best == null || diff < best!!.daysRemaining)) {
                    best = NextFeast(f.name, f.en, j, diff)
                }
            }
            getBahireHasab(y).movable.filter { !it.isFast }.forEach { m ->
                val diff = m.jdn - todayJdn
                if (diff >= 0 && (best == null || diff < best!!.daysRemaining)) {
                    best = NextFeast(m.name, m.en, m.jdn, diff)
                }
            }
        }
        return best
    }

    fun getSunTimesEAT(year: Int, month: Int, day: Int, lat: Double, lon: Double): SunTimes {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(year, month - 1, day, 12, 0, 0)
        }
        val doy = cal.get(Calendar.DAY_OF_YEAR)
        val rad = PI / 180.0
        val gamma = (2.0 * PI / 365.0) * (doy - 1)
        val eqTime = 229.18 * (0.000075 + 0.001868 * cos(gamma) - 0.032077 * sin(gamma)
            - 0.014615 * cos(2 * gamma) - 0.040849 * sin(2 * gamma))
        val decl = 0.006918 - 0.399912 * cos(gamma) + 0.070257 * sin(gamma)
            - 0.006758 * cos(2 * gamma) + 0.000907 * sin(2 * gamma)
            - 0.002697 * cos(3 * gamma) + 0.00148 * sin(3 * gamma)
        val cosHa = (cos(90.833 * rad) / (cos(lat * rad) * cos(decl)) - tan(lat * rad) * tan(decl))
        val haDeg = acos(max(-1.0, min(1.0, cosHa))) / rad
        val tzOffset = 180.0 // EAT UTC+3
        val sunriseMin = 720.0 - 4.0 * (lon + haDeg) - eqTime + tzOffset
        val sunsetMin = 720.0 - 4.0 * (lon - haDeg) - eqTime + tzOffset

        fun formatMin(mins: Double): FormattedTime {
            val total = mod(mins.roundToInt(), 1440)
            val h24 = total / 60
            val mi = total % 60
            return FormattedTime(h24, mi, getEthHour12(h24), getEthPeriod(h24))
        }
        return SunTimes(formatMin(sunriseMin), formatMin(sunsetMin))
    }

    fun buildIcs(items: List<Triple<Int, String, String>>, calName: String): String {
        fun esc(s: String) = s.replace("\\", "\\\\").replace(",", "\\,").replace(";", "\\;").replace("\n", "\\n")
        fun fmtDate(g: GregDate) = "%04d%02d%02d".format(g.year, g.month, g.day)
        val sb = StringBuilder()
        sb.append("BEGIN:VCALENDAR\r\nVERSION:2.0\r\nPRODID:-//EthiopianOrthodoxCalendar//Native\r\n")
        sb.append("X-WR-CALNAME:${esc(calName)}\r\n")
        items.forEachIndexed { idx, (jdn, title, desc) ->
            val g = jdnToGreg(jdn)
            val gNext = jdnToGreg(jdn + 1)
            sb.append("BEGIN:VEVENT\r\n")
            sb.append("UID:eth-$jdn-$idx@orthodoxclock.native\r\n")
            sb.append("DTSTART;VALUE=DATE:${fmtDate(g)}\r\n")
            sb.append("DTEND;VALUE=DATE:${fmtDate(gNext)}\r\n")
            sb.append("SUMMARY:${esc(title)}\r\n")
            sb.append("DESCRIPTION:${esc(desc)}\r\n")
            sb.append("END:VEVENT\r\n")
        }
        sb.append("END:VCALENDAR\r\n")
        return sb.toString()
    }

    fun nextOccurrenceJdn(ev: PersonalEvent, todayJdn: Int, todayEth: EthDate): Int {
        if (!ev.yearly) return ethToJdn(ev.year, ev.month, ev.day)
        val d1 = min(ev.day, ethMonthDays(todayEth.year, ev.month))
        val j1 = ethToJdn(todayEth.year, ev.month, d1)
        if (j1 >= todayJdn) return j1
        val d2 = min(ev.day, ethMonthDays(todayEth.year + 1, ev.month))
        return ethToJdn(todayEth.year + 1, ev.month, d2)
    }

    fun formatDualDate(greg: GregDate): String {
        val m = GREG_SHORT.getOrElse(greg.month - 1) { "" }
        return "$m ${greg.day}, ${greg.year}"
    }

    fun floorDivModNote(): Double = floor(0.0)
}
