package org.example.session13.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.session13.dto.payment.PaymentRequest;
import org.example.session13.dto.payment.PaymentResponse;
import org.example.session13.exception.BadRequestException;
import org.example.session13.exception.ResourceNotFoundException;
import org.example.session13.model.*;
import org.example.session13.repository.BookingRepository;
import org.example.session13.repository.PaymentRepository;
import org.example.session13.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    @Transactional
    public PaymentResponse processPayment(PaymentRequest request, String customerEmail) {
        log.info("Processing payment for booking ID: {} via {}", request.getBookingId(), request.getMethod());
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        User user = userRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getRole() == Role.CUSTOMER && !booking.getCustomer().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied: Cannot process payment for another customer's booking");
        }

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BadRequestException("Payment can only be processed for PENDING bookings");
        }

        if (paymentRepository.findByBookingId(booking.getId()).isPresent()) {
            throw new BadRequestException("Payment has already been processed for this booking");
        }

        String txnRef = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        
        Payment payment = Payment.builder()
                .booking(booking)
                .amount(booking.getTotalPrice())
                .method(request.getMethod())
                .status(PaymentStatus.COMPLETED)
                .transactionReference(txnRef)
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        booking.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(booking);

        return mapToResponse(savedPayment);
    }

    public PaymentResponse getPaymentByBookingId(Long bookingId, String email) {
        Payment payment = paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for booking ID: " + bookingId));

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getRole() == Role.CUSTOMER && !payment.getBooking().getCustomer().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied to view this payment");
        }

        return mapToResponse(payment);
    }

    private PaymentResponse mapToResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .bookingId(payment.getBooking().getId())
                .amount(payment.getAmount())
                .method(payment.getMethod())
                .status(payment.getStatus())
                .transactionReference(payment.getTransactionReference())
                .paymentDate(payment.getPaymentDate())
                .build();
    }
}
