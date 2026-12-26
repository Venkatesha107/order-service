package com.venkat.orders;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)          // web layer only: this controller, Jackson, validation, @ControllerAdvice
class OrderControllerSliceTest {

    @Autowired MockMvc mockMvc;             // fake HTTP through the real DispatcherServlet
    @MockBean  OrderService orderService;   // the controller's dependency, replaced by a Mockito mock

    @Test
    void invalidIdGives400WithApiErrorBody() throws Exception {
        when(orderService.findById(0L))
                .thenThrow(new IllegalArgumentException("id must be positive, got 0"));

        mockMvc.perform(get("/orders/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("id must be positive, got 0"))
                .andExpect(jsonPath("$.path").value("/orders/0"));
    }

    @Test
    void existingOrderIsReturnedAsResponse() throws Exception {
        Order order = new Order(1L, "product-" + 1, 3, new BigDecimal("354.00"));
        ReflectionTestUtils.setField(order, "version", 3);
        when(orderService.findById(1L)).thenReturn(Optional.of(order));

        mockMvc.perform(get("/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.total").value(354.00))
                .andExpect(jsonPath("$.version").value(3));
    }
}