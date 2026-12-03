package com.example.backend.controller;

import com.example.backend.dto.OrderResponse;
import com.example.backend.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // カートの商品から注文を作成する
    @PostMapping
    public OrderResponse createOrder(@RequestParam("userId") Long userId) {
        return orderService.createOrder(userId);
    }

    // 注文の詳細を取得する
    @GetMapping("/{orderId}")
    public OrderResponse getOrderDetail(
            @PathVariable("orderId") Long orderId,
            @RequestParam("userId") Long userId
    ) {
        return orderService.getOrderDetail(orderId, userId);
    }
}