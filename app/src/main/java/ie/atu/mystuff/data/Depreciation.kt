package ie.atu.mystuff.data

import kotlin.math.roundToLong

const val DEFAULT_YEARLY_DROP_PERCENT = 10
const val MAX_YEARLY_DROP_PERCENT = 50

private const val MILLIS_IN_YEAR = 365.25 * 24 * 60 * 60 * 1000
private const val SMALLEST_SHARE = 0.1

// A thing loses the same part of its price every year and never falls under a tenth of it
fun currentValueOf(price: Double, purchaseDate: Long, now: Long, yearlyDropPercent: Int): Double {
    val years = (now - purchaseDate) / MILLIS_IN_YEAR
    if (years <= 0.0) return price

    val sharePaid = 1.0 - years * yearlyDropPercent / 100.0
    val value = price * sharePaid.coerceAtLeast(SMALLEST_SHARE)
    return (value * 100).roundToLong() / 100.0
}
