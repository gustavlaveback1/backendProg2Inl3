package se.yrgo.theater.control

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.ModelAttribute
import se.yrgo.theater.model.CheckAvailabilityBackingBean
import se.yrgo.theater.services.TheaterService
import se.yrgo.theater.services.BookingService
import se.yrgo.theater.data.SeatRepository

@Controller
class MainController(
    private val theaterService: TheaterService,
    private val bookingService: BookingService,
    private val seatRepository: SeatRepository
) {

    @GetMapping("/")
    fun showBookingPage(model: Model): String {

        val bean = CheckAvailabilityBackingBean()

        model.addAttribute("bean", bean)

        return "seatBooking"
    }

    @PostMapping("/checkAvailability")
    fun checkAvailability(
        @ModelAttribute("bean") bean: CheckAvailabilityBackingBean,
        model: Model
    ): String {

        val seat = theaterService.find(
            bean.selectedSeatNum,
            bean.selectedSeatRow
        )

        if (seat != null) {

            if (bookingService.isSeatFree(seat)) {
                bean.result = "Platsen är ledig!"
            } else {
                bean.result = "Platsen är redan bokad!"
            }

        } else {
            bean.result = "Platsen kunde inte hittas!"
        }

        model.addAttribute("bean", bean)
        return "seatBooking"
    }

    @GetMapping("/bootstrap")
    fun createInitialData(model: Model): String {

        val seats = theaterService.findAll()

        seatRepository.saveAll(seats)

        return showBookingPage(model)
    }
}