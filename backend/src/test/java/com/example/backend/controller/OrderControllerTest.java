package com.example.backend.controller;

import com.example.backend.dto.OrderResponse;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

    @Test
    void ユーザーIDがない場合は注文履歴を取得できない() throws Exception {
        // userIdを指定せずにリクエストする
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isBadRequest());

        // Serviceが呼ばれていないことを確認する
        verifyNoInteractions(orderService);
    }

    @Test
    void ユーザーIDが数値でない場合は注文履歴を取得できない() throws Exception {
        // userIdに数値ではない文字列を指定する
        mockMvc.perform(get("/api/orders").param("userId", "abc"))
                .andExpect(status().isBadRequest());

        // Serviceが呼ばれていないことを確認する
        verifyNoInteractions(orderService);
    }

    @Test
    void 注文を作成する() throws Exception {
        Long userId = 1L;

        OrderResponse order = new OrderResponse(
                10L,
                3000,
                "COMPLETED",
                LocalDateTime.of(2026, 1, 1, 12, 0),
                List.of(new OrderResponse.Item(
                        100L,
                        "テスト商品",
                        1500,
                        2
                ))
        );

        when(orderService.createOrder(userId)).thenReturn(order);

        mockMvc.perform(post("/api/orders").param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(10))
                .andExpect(jsonPath("$.totalPrice").value(3000))
                .andExpect(jsonPath("$.items[0].productId").value(100))
                .andExpect(jsonPath("$.items[0].productName").value("テスト商品"))
                .andExpect(jsonPath("$.items[0].quantity").value(2));

        verify(orderService).createOrder(userId);
    }

    @Test
    void ユーザーIDがない場合は注文を作成できない() throws Exception {
        // userIdを指定せずにPOSTリクエストを送る
        mockMvc.perform(post("/api/orders"))
                .andExpect(status().isBadRequest());

        // Serviceが呼ばれていないことを確認する
        verifyNoInteractions(orderService);
    }

    @Test
    void ユーザーIDが数値でない場合は注文を作成できない() throws Exception {
        mockMvc.perform(post("/api/orders").param("userId", "abc"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(orderService);
    }

    @Test
    void 指定した注文の詳細を取得する() throws Exception {
        Long orderId = 10L;
        Long userId = 1L;

        OrderResponse order = new OrderResponse(
                orderId,
                3000,
                "COMPLETED",
                LocalDateTime.of(2026, 1, 1, 12, 0),
                List.of(new OrderResponse.Item(
                        100L,
                        "テスト商品",
                        1500,
                        2
                ))
        );

        when(orderService.getOrderDetail(orderId, userId)).thenReturn(order);

        mockMvc.perform(get("/api/orders/{orderId}", orderId)
                        .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(10))
                .andExpect(jsonPath("$.totalPrice").value(3000))
                .andExpect(jsonPath("$.items[0].productName").value("テスト商品"))
                .andExpect(jsonPath("$.items[0].quantity").value(2));

        verify(orderService).getOrderDetail(orderId, userId);
    }

    @Test
    void ユーザーIDがない場合は注文詳細を取得できない() throws Exception {
        mockMvc.perform(get("/api/orders/{orderId}", 10L))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(orderService);
    }

    @Test
    void ユーザーIDが数値でない場合は注文詳細を取得できない() throws Exception {
        mockMvc.perform(get("/api/orders/{orderId}", 10L)
                        .param("userId", "abc"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(orderService);
    }
}
