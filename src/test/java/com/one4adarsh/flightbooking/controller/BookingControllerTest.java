package com.one4adarsh.flightbooking.controller;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.one4adarsh.flightbooking.domain.Booking;
import com.one4adarsh.flightbooking.service.FlightBookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(BookingController.class)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FlightBookingService flightBookingService;

    @Test
    void bookReturns201AndBodyOnValidRequest() throws Exception {
        given(flightBookingService.book("AA100", "Ada"))
                .willReturn(new Booking("bk-1", "AA100", "Ada"));

        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"flightNumber\":\"AA100\",\"passengerName\":\"Ada\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bookingId").value("bk-1"))
                .andExpect(jsonPath("$.flightNumber").value("AA100"))
                .andExpect(jsonPath("$.passengerName").value("Ada"));

        verify(flightBookingService).book("AA100", "Ada");
    }

    @Test
    void bookReturns400WhenPassengerNameIsBlank() throws Exception {
        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"flightNumber\":\"AA100\",\"passengerName\":\"\"}"))
                .andExpect(status().isBadRequest());

        verify(flightBookingService, never()).book(anyString(), anyString());
    }

    @Test
    void bookReturns400WhenFlightNumberIsBlank() throws Exception {
        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"flightNumber\":\"  \",\"passengerName\":\"Ada\"}"))
                .andExpect(status().isBadRequest());

        verify(flightBookingService, never()).book(anyString(), anyString());
    }
}
