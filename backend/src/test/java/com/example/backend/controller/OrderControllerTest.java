package com.example.backend.controller;

import com.example.backend.dto.OrderSummaryResponse;
import com.example.backend.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @Test
    void 指定したユーザーの注文履歴を取得する() throws Exception {
        // Serviceのモックが返す注文履歴を用意する
        Long userId = 1L;

        OrderSummaryResponse order = new OrderSummaryResponse(
                10L,
                3000,
                "COMPLETED",
                LocalDateTime.of(2026, 1, 1, 12, 0)
        );

        when(orderService.getOrdersByUserId(userId))
                .thenReturn(List.of(order));

        // リクエストを送り、レスポンスを確認する
        mockMvc.perform(get("/api/orders").param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].orderId").value(10))
                .andExpect(jsonPath("$[0].totalPrice").value(3000))
                .andExpect(jsonPath("$[0].status").value("COMPLETED"));

        // 正しいユーザーIDでServiceが呼ばれたことを確認する
        verify(orderService).getOrdersByUserId(userId);
    }

}
