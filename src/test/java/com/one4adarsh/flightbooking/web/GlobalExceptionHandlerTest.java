package com.one4adarsh.flightbooking.web;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.one4adarsh.flightbooking.exception.FlightAlreadyExistsException;
import com.one4adarsh.flightbooking.exception.FlightBusyException;
import com.one4adarsh.flightbooking.exception.FlightNotFoundException;
import com.one4adarsh.flightbooking.exception.FlightSoldOutException;
import com.one4adarsh.flightbooking.service.FlightBookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest({BookingController.class, FlightController.class})
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FlightBookingService flightBookingService;

    @Test
    void flightNotFoundMapsTo404() throws Exception {
        given(flightBookingService.book(anyString(), anyString()))
                .willThrow(new FlightNotFoundException("AA100"));

        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"flightNumber\":\"AA100\",\"passengerName\":\"Ada\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("FLIGHT_NOT_FOUND"));
    }

    @Test
    void soldOutMapsTo409() throws Exception {
        given(flightBookingService.book(anyString(), anyString()))
                .willThrow(new FlightSoldOutException("AA100"));

        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"flightNumber\":\"AA100\",\"passengerName\":\"Ada\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("SOLD_OUT"));
    }

    @Test
    void flightBusyMapsTo429() throws Exception {
        given(flightBookingService.book(anyString(), anyString()))
                .willThrow(new FlightBusyException("AA100"));

        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"flightNumber\":\"AA100\",\"passengerName\":\"Ada\"}"))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value("FLIGHT_BUSY"));
    }

    @Test
    void flightAlreadyExistsMapsTo409() throws Exception {
        given(flightBookingService.registerFlight(anyString(), anyInt()))
                .willThrow(new FlightAlreadyExistsException("AA100"));

        mockMvc.perform(post("/flights")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"flightNumber\":\"AA100\",\"capacity\":100}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("FLIGHT_EXISTS"));
    }

    @Test
    void validationFailureMapsTo400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"flightNumber\":\"AA100\",\"passengerName\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors[0].field").value("passengerName"));
    }
}
