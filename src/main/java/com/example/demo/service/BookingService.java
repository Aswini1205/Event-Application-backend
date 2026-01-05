package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.demo.entity.Booking;
import com.example.demo.repository.BookingRepository;

import java.util.List;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    // Save new booking
    public Booking bookEvent(Booking booking) {
        return bookingRepository.save(booking);
    }

    // Get all bookings
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    // Get bookings by phone
    public List<Booking> getBookingsByPhone(String phone) {
        return bookingRepository.findByPhone(phone);
    }

    // Update booking
    public Booking updateBooking(Long id, Booking bookingDetails) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with id " + id));

        booking.setEventName(bookingDetails.getEventName());
        booking.setEventDate(bookingDetails.getEventDate());
        booking.setNoOfGuests(bookingDetails.getNoOfGuests());
        booking.setEventType(bookingDetails.getEventType());
        booking.setPackageType(bookingDetails.getPackageType());
        booking.setPhone(bookingDetails.getPhone());
        booking.setSpecialRequests(bookingDetails.getSpecialRequests());

        return bookingRepository.save(booking);
    }

    // Delete booking
    public void deleteBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with id " + id));
        bookingRepository.delete(booking);
    }
}
