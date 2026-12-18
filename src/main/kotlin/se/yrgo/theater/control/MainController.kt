package se.yrgo.theater.control

import org.springframework.ui.Model
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PostMapping
import se.yrgo.theater.data.SeatRepository
import se.yrgo.theater.services.BookingService
import se.yrgo.theater.services.TheaterService

@Controller
class MainController(
    private val theaterService: TheaterService,
    private val bookingService: BookingService,
    private val seatRepository: SeatRepository
    ) {

    @GetMapping("/")
    fun homePage(model: Model): String {
        val bean = CheckAvailabilityBackingBean()
        model.addAttribute("bean", bean)
        return "seatBooking"
    }

    @PostMapping("/checkAvailability")
    fun checkAvailability(
        @ModelAttribute("bean") bean: CheckAvailabilityBackingBean,
        model: Model
    ): String {
        val seat = theaterService.find(bean.selectedSeatNum, bean.selectedSeatRow)

        bean.result = when {
            seat == null -> "Plats ${bean.selectedSeatRow}${bean.selectedSeatNum} finns inte."
            bookingService.isSeatFree(seat) -> "Plats ${seat.seatRow}${seat.num} är ledig (${seat.description}, ${seat.price} kr)."
            else -> "Plats ${seat.seatRow}${seat.num} är redan bokad."
        }

        model.addAttribute("bean", bean)
        return "seatBooking"
    }

    @GetMapping("/bootstrap")
    fun createInitialData(model: Model): String {
        val seats = theaterService.seats
        seatRepository.saveAll(seats)
        return homePage(model)
    }

}