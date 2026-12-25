package baltiapps.migrate.domain.common.utils

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class StringUtilsTest {

    // ---- getHumanReadableTimeDuration ----

    private fun duration(ms: Long) = StringUtils.getHumanReadableTimeDuration(ms)

    @Test
    fun duration_zero_isSecondsOnly() = assertEquals("0s", duration(0))

    @Test
    fun duration_subSecond_truncatesToZeroSeconds() = assertEquals("0s", duration(999))

    @Test
    fun duration_subMinute() = assertEquals("45s", duration(45_000))

    @Test
    fun duration_justUnderMinute() = assertEquals("59s", duration(59_999))

    @Test
    fun duration_exactMinute() = assertEquals("1m 0s", duration(60_000))

    @Test
    fun duration_minutesAndSeconds() = assertEquals("1m 30s", duration(90_000))

    @Test
    fun duration_justUnderHour() = assertEquals("59m 59s", duration(3_599_000))

    @Test
    fun duration_exactHour() = assertEquals("1h 0m 0s", duration(3_600_000))

    @Test
    fun duration_hoursMinutesSeconds() = assertEquals("1h 1m 1s", duration(3_661_000))

    @Test
    fun duration_multiHour_notCappedOrWrapped() {
        // 25h 30m 15s
        assertEquals("25h 30m 15s", duration(25 * 3_600_000L + 30 * 60_000L + 15_000L))
    }

    // ---- getHumanReadableSize ----

    private fun size(bytes: Long) = StringUtils.getHumanReadableSize(bytes)

    @Test
    fun size_zero() = assertEquals("0 B", size(0))

    @Test
    fun size_smallBytes() = assertEquals("512 B", size(512))

    @Test
    fun size_justUnder1KB_isBytes() = assertEquals("1023 B", size(1023))

    @Test
    fun size_exactly1KB_isKb() = assertEquals("1.00 KB", size(1024))

    @Test
    fun size_midRangeKb_twoDecimals() = assertEquals("1.50 KB", size(1536))

    @Test
    fun size_kbRounding() = assertEquals("1.00 KB", size(1025)) // 1.0009765... -> 1.00

    @Test
    fun size_justUnder1MB_isKb() = assertEquals("1024.00 KB", size(1024L * 1024 - 1))

    @Test
    fun size_exactly1MB_isMb() = assertEquals("1.00 MB", size(1024L * 1024))

    @Test
    fun size_midRangeMb() = assertEquals("2.50 MB", size((2.5 * 1024 * 1024).toLong()))

    @Test
    fun size_justUnder1GB_isMb() = assertEquals("1024.00 MB", size(1024L * 1024 * 1024 - 1))

    @Test
    fun size_exactly1GB_isGb() = assertEquals("1.00 GB", size(1024L * 1024 * 1024))

    @Test
    fun size_largeMultiGb() = assertEquals("10.00 GB", size(10L * 1024 * 1024 * 1024))

    @Test
    fun size_largeFractionalGb() = assertEquals("1.50 GB", size(3L * 1024 * 1024 * 1024 / 2))

    @Test
    fun size_usesPeriodDecimalSeparator_regardlessOfDefaultLocale() {
        val original = Locale.getDefault()
        try {
            Locale.setDefault(Locale.GERMANY) // would produce "1,50 KB" with default locale
            assertEquals("1.50 KB", size(1536))
        } finally {
            Locale.setDefault(original)
        }
    }
}
