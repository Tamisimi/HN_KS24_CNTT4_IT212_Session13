package org.example.session13.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.session13.config.JwtService;
import org.example.session13.dto.booking.BookingRequest;
import org.example.session13.dto.booking.BookingResponse;
import org.example.session13.model.BookingStatus;
import org.example.session13.service.BookingService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = BookingController.class)
public class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BookingService bookingService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private UserDetailsService userDetailsService;

    @Test
    @WithMockUser(username = "customer@example.com", roles = {"CUSTOMER"})
    public void createBooking_Success() throws Exception {
        BookingRequest request = BookingRequest.builder()
                .roomId(1L)
                .checkInDate(LocalDate.now().plusDays(1))
                .checkOutDate(LocalDate.now().plusDays(5))
                .build();

        BookingResponse response = BookingResponse.builder()
                .id(1L)
                .customerId(2L)
                .customerEmail("customer@example.com")
                .roomId(1L)
                .roomNumber("101")
                .checkInDate(request.getCheckInDate())
                .checkOutDate(request.getCheckOutDate())
                .totalPrice(BigDecimal.valueOf(400.0))
                .status(BookingStatus.PENDING)
                .build();

        Mockito.when(bookingService.createBooking(any(BookingRequest.class), eq("customer@example.com")))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/bookings")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.totalPrice").value(400.0))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @WithMockUser(username = "receptionist@example.com", roles = {"RECEPTIONIST"})
    public void checkIn_ByReceptionist_Success() throws Exception {
        BookingResponse response = BookingResponse.builder()
                .id(1L)
                .status(BookingStatus.CONFIRMED)
                .build();

        Mockito.when(bookingService.checkIn(eq(1L))).thenReturn(response);

        mockMvc.perform(put("/api/v1/bookings/1/check-in")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    @WithMockUser(username = "receptionist@example.com", roles = {"RECEPTIONIST"})
    public void checkOut_ByReceptionist_Success() throws Exception {
        BookingResponse response = BookingResponse.builder()
                .id(1L)
                .status(BookingStatus.COMPLETED)
                .build();

        Mockito.when(bookingService.checkOut(eq(1L))).thenReturn(response);

        mockMvc.perform(put("/api/v1/bookings/1/check-out")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    @WithMockUser(username = "customer@example.com", roles = {"CUSTOMER"})
    public void cancelBooking_Success() throws Exception {
        BookingResponse response = BookingResponse.builder()
                .id(1L)
                .status(BookingStatus.CANCELLED)
                .build();

        Mockito.when(bookingService.cancelBooking(eq(1L), eq("customer@example.com"))).thenReturn(response);

        mockMvc.perform(post("/api/v1/bookings/1/cancel")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }
}
