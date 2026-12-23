package nl.pluralsight.stagepass.service;

import nl.pluralsight.stagepass.exception.InsufficientSeatsException;
import nl.pluralsight.stagepass.model.Booking;
import nl.pluralsight.stagepass.model.Concert;
import nl.pluralsight.stagepass.repository.BookingRepository;
import nl.pluralsight.stagepass.repository.ConcertRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ConcertRepository concertRepository;

    public BookingService(BookingRepository bookingRepository, ConcertRepository concertRepository) {
        this.bookingRepository = bookingRepository;
        this.concertRepository = concertRepository;
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Optional<Booking> getBookingById(Long id) {
        return bookingRepository.findById(id);
    }


        // BUG-05: Filter bookings by concert ID
    public List<Booking> getBookingsByConcert(Long concertId) {
            return bookingRepository.findByConcertId(concertId);
        }
        // return bookingRepository.findAll();  BUG_05


    @Transactional
    public Booking createBooking(Booking booking) {
        Concert concert = concertRepository.findById(booking.getConcert().getId())
                .orElseThrow(() -> new RuntimeException("Concert not found"));

        // Compute total price
        //booking.setTotalPrice(BigDecimal.ZERO);

        // BUG-04: Calculate total price using BigDecimal
// booking.setTotalPrice(BigDecimal.ZERO);

        BigDecimal totalPrice = concert.getTicketPrice()
                .multiply(BigDecimal.valueOf(booking.getNumberOfTickets()));

        booking.setTotalPrice(totalPrice);

        // Set booking date and concert reference
        booking.setBookingDate(LocalDate.now());
        booking.setConcert(concert);

        // BUG-02: Decrease available seats
        concert.setAvailableSeats(
                concert.getAvailableSeats() - booking.getNumberOfTickets()
        );

        return bookingRepository.save(booking);
    }

    public boolean cancelBooking(Long id) {
        if (bookingRepository.existsById(id)) {
            bookingRepository.deleteById(id);
            return true;
        }
        return false;
    }

}
