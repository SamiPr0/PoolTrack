package com.github.se.pooltrack.ui.subscription.passes

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.github.se.pooltrack.model.subscription.Subscription
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.Period
import java.time.ZoneId

/** A quick preset offered when picking a date-based expiration - covers the common cases. */
internal enum class DatePreset(val label: String, val period: Period) {
  ONE_MONTH("1 month", Period.ofMonths(1)),
  SIX_MONTHS("6 months", Period.ofMonths(6)),
  ONE_YEAR("1 year", Period.ofYears(1)),
}

/** [purchasedOn] plus this preset's period, i.e. the expiration date - not counted from today. */
internal fun DatePreset.expiresAtEpochMilli(
    purchasedOn: LocalDate,
    zone: ZoneId = ZoneId.systemDefault(),
): Long = purchasedOn.plus(period).startOfDayEpochMilli(zone)

/** The first instant of this day, as epoch milliseconds. */
internal fun LocalDate.startOfDayEpochMilli(zone: ZoneId = ZoneId.systemDefault()): Long =
    atStartOfDay(zone).toInstant().toEpochMilli()

/** The day this pass was bought, or `null` if not recorded. */
private val Subscription.purchaseDate: LocalDate?
  get() = purchasedAtEpochMilli?.let {
    Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate()
  }

/** Which kind of validity a pass has. */
internal enum class ExpirationMode(val label: String) {
  NONE("No limit"),
  DATE("By date"),
  ENTRIES("By entries"),
}

/**
 * The validity and price being entered for a pass, starting from those of [initial] when one is
 * edited. The name is not part of it: it follows the picked file until the user types one.
 */
@Stable
internal class PassFormState(initial: Subscription?) {
  /** While editing, no preset picked means "keep the date it already has". */
  val keptExpiry: Long? = initial?.expiresAtEpochMilli
  var mode by
      mutableStateOf(
          when {
            initial?.expiresAtEpochMilli != null -> ExpirationMode.DATE
            initial?.maxEntries != null -> ExpirationMode.ENTRIES
            else -> ExpirationMode.NONE
          }
      )
  var selectedPreset by mutableStateOf<DatePreset?>(null)
  /** A new pass is assumed bought today; a saved one only has the day it was recorded with. */
  var purchaseDate by mutableStateOf(if (initial == null) LocalDate.now() else initial.purchaseDate)
  var entriesText by mutableStateOf(initial?.maxEntries?.toString() ?: "")
    private set

  var priceText by
      mutableStateOf(
          initial?.price?.let { BigDecimal.valueOf(it).stripTrailingZeros().toPlainString() } ?: ""
      )
    private set

  /** Whether the chosen kind of validity has all it needs. */
  val isValidityComplete: Boolean
    get() =
        when (mode) {
          ExpirationMode.NONE -> true
          // A preset counts from the day it was bought, so it needs one.
          ExpirationMode.DATE ->
              if (selectedPreset != null) purchaseDate != null else keptExpiry != null
          ExpirationMode.ENTRIES -> entryCount > 0
        }

  private val entryCount: Int
    get() = entriesText.toIntOrNull() ?: 0

  val expiresAtEpochMilli: Long?
    get() =
        if (mode == ExpirationMode.DATE) {
          selectedPreset?.let { preset ->
            purchaseDate?.let { preset.expiresAtEpochMilli(purchasedOn = it) }
          } ?: keptExpiry
        } else {
          null
        }

  /** The day it was bought, `null` unless it is a date-based pass with a known one. */
  val purchasedAtEpochMilli: Long?
    get() = purchaseDate.takeIf { mode == ExpirationMode.DATE }?.startOfDayEpochMilli()

  val maxEntries: Int?
    get() = if (mode == ExpirationMode.ENTRIES) entriesText.toIntOrNull() else null

  val price: Double?
    get() = priceText.toDoubleOrNull()

  fun onEntriesTyped(text: String) {
    entriesText = text.filter(Char::isDigit)
  }

  /** Moves the number of entries by [delta], never under [MIN_ENTRIES]. */
  fun stepEntries(delta: Int) {
    entriesText = (entryCount + delta).coerceAtLeast(MIN_ENTRIES).toString()
  }

  fun onPriceTyped(text: String) {
    priceText = text.filter { it.isDigit() || it == '.' }
  }
}

/** The fewest entries a pass can be good for. */
private const val MIN_ENTRIES = 1
