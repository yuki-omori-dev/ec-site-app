package com.example.backend.service;

import com.example.backend.entity.User;
import com.example.backend.repository.CartItemRepository;
import com.example.backend.repository.OrderItemRepository;
import com.example.backend.repository.OrderRepository;
import com.example.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class OrderServiceTest {

    @Test
    void カートが空の場合は注文を作成しない() {
        // テスト用のRepositoryを用意する
        OrderRepository orderRepository = mock(OrderRepository.class);
        OrderItemRepository orderItemRepository = mock(OrderItemRepository.class);
        CartItemRepository cartItemRepository = mock(CartItemRepository.class);
        UserRepository userRepository = mock(UserRepository.class);

        OrderService orderService = new OrderService(
                orderRepository,
                orderItemRepository,
                cartItemRepository,
                userRepository
        );

        // ユーザーは存在するが、カートは空という状態を用意する
        Long userId = 1L;
        User user = new User();
        user.setId(userId);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(cartItemRepository.findByUserId(userId)).thenReturn(List.of());

        // 注文するとエラーになることを確認する
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.createOrder(userId)
        );

        assertEquals("カートが空です", exception.getMessage());

        // 注文・注文明細の保存や、カート明細の削除が行われないことを確認する
        verifyNoInteractions(orderRepository, orderItemRepository);
        verify(cartItemRepository, never()).deleteAll(anyList());
    }
}