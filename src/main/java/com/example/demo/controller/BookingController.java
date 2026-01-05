package com.example.demo.controller;

import com.example.demo.entity.Booking;
import com.example.demo.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "http://localhost:3000")
public class BookingController {

    @Autowired
    private BookingRepository bookingRepo;

    // Create booking
    @PostMapping
    public Booking createBooking(@RequestBody Booking booking) {
        return bookingRepo.save(booking);
    }

    // Get all bookings (for admin)
    @GetMapping
    public List<Booking> getAllBookings() {
        return bookingRepo.findAll();
    }

    // Get bookings by user phone (for user)
    @GetMapping("/user/{phone}")
    public List<Booking> getBookingsByPhone(@PathVariable String phone) {
        return bookingRepo.findByPhone(phone);
    }

    // Update booking
    @PutMapping("/{id}")
    public Booking updateBooking(@PathVariable Long id, @RequestBody Booking bookingDetails) {
        Booking booking = bookingRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with id " + id));

        booking.setEventName(bookingDetails.getEventName());
        booking.setEventDate(bookingDetails.getEventDate());
        booking.setNoOfGuests(bookingDetails.getNoOfGuests());
        booking.setEventType(bookingDetails.getEventType());
        booking.setPackageType(bookingDetails.getPackageType());
        booking.setPhone(bookingDetails.getPhone());
        booking.setSpecialRequests(bookingDetails.getSpecialRequests());

        return bookingRepo.save(booking);
    }

    // Delete booking
    @DeleteMapping("/{id}")
    public void deleteBooking(@PathVariable Long id) {
        Booking booking = bookingRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with id " + id));
        bookingRepo.delete(booking);
    }
}
