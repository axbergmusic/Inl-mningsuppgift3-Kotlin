package se.yrgo.theater.services

import org.springframework.stereotype.Service
import se.yrgo.theater.domain.Seat
import java.math.BigDecimal

@Service
class TheaterService {

    private val hiddenSeats = mutableListOf<Seat>()

    val seats: List<Seat>
        get() = hiddenSeats.toList()

    init {
        for (row in 'A'..'O') {
            for (num in 1..36) {
                hiddenSeats.add(Seat(row, num, getPrice(row, num), getDescription(row, num)))
            }
        }
    }

    fun find(num: Int, row: Char): Seat? {
        return hiddenSeats.firstOrNull { it.num == num && it.seatRow == row }
    }

    private fun getPrice(row: Char, num: Int): BigDecimal {
        return when {
            row >= 'N' -> BigDecimal("14.50")
            num <= 3 || num >= 34 -> BigDecimal("16.50")
            row == 'A' -> BigDecimal("21")
            else -> BigDecimal("18")
        }
    }

    private fun getDescription(row: Char, num: Int): String {
        return when {
            row == 'O' -> "Back Row"
            row == 'N' -> "Cheaper Seat"
            num <= 3 || num >= 34 -> "Restricted View"
            row <= 'B' -> "Best View"
            else -> "Standard Seat"
        }
    }
}