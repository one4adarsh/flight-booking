package com.one4adarsh.flightbooking.controller;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.one4adarsh.flightbooking.service.FlightBookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(FlightController.class)
class FlightControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FlightBookingService flightBookingService;

    @Test
    void registerReturns201OnValidRequest() throws Exception {
        mockMvc.perform(post("/flights")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"flightNumber\":\"AA100\",\"capacity\":5}"))
                .andExpect(status().isCreated());

        verify(flightBookingService).registerFlight("AA100", 5);
    }

    @Test
    void registerReturns400WhenFlightNumberIsBlank() throws Exception {
        mockMvc.perform(post("/flights")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"flightNumber\":\"  \",\"capacity\":5}"))
                .andExpect(status().isBadRequest());

        verify(flightBookingService, never()).registerFlight(anyString(), anyInt());
    }

    @Test
    void registerReturns400WhenCapacityIsNotPositive() throws Exception {
        mockMvc.perform(post("/flights")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"flightNumber\":\"AA100\",\"capacity\":0}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registerReturns400WhenCapacityIsMissing() throws Exception {
        mockMvc.perform(post("/flights")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"flightNumber\":\"AA100\"}"))
                .andExpect(status().isBadRequest());
    }
}
