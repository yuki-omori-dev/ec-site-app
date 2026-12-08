package com.example.backend.service;

import com.example.backend.entity.User;
import com.example.backend.repository.CartItemRepository;
import com.example.backend.repository.OrderItemRepository;
import com.example.backend.repository.OrderRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.entity.CartItem;
import com.example.backend.entity.Product;
import com.example.backend.dto.OrderResponse;
import com.example.backend.entity.Order;
import com.example.backend.entity.OrderItem;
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
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;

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

    @Test
    void 在庫が不足している場合は注文を作成しない() {
        // Repositoryの代役とテスト対象のServiceを用意する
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

        Long userId = 1L;
        User user = new User();
        user.setId(userId);

        // 在庫1個の商品を、カートに2個入れている状態を用意する
        Product product = new Product();
        product.setId(10L);
        product.setName("テスト商品");
        product.setPrice(500);
        product.setStock(1);

        CartItem cartItem = new CartItem();
        cartItem.setUser(user);
        cartItem.setProduct(product);
        cartItem.setQuantity(2);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(cartItemRepository.findByUserId(userId)).thenReturn(List.of(cartItem));

        // 在庫不足のエラーが発生することを確認する
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.createOrder(userId)
        );

        assertEquals("在庫が不足しています。商品ID: 10", exception.getMessage());

        // 注文保存・カート削除が行われず、在庫も変わらないことを確認する
        verifyNoInteractions(orderRepository, orderItemRepository);
        verify(cartItemRepository, never()).deleteAll(anyList());
        assertEquals(1, product.getStock());
    }

    @Test
    void 在庫が十分な場合は注文を作成する() {
        // Repositoryの代役とテスト対象のServiceを用意する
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

        Long userId = 1L;
        User user = new User();
        user.setId(userId);

        // 1個500円、在庫5個の商品を2個注文する
        Product product = new Product();
        product.setId(10L);
        product.setName("テスト商品");
        product.setPrice(500);
        product.setStock(5);

        CartItem cartItem = new CartItem();
        cartItem.setUser(user);
        cartItem.setProduct(product);
        cartItem.setQuantity(2);

        List<CartItem> cartItems = List.of(cartItem);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(cartItemRepository.findByUserId(userId)).thenReturn(cartItems);

        // 注文を保存すると、IDが付いた注文を返すように設定する
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order savedOrder = invocation.getArgument(0);
            savedOrder.setId(100L);
            return savedOrder;
        });

        // 注文処理を実行する
        OrderResponse response = orderService.createOrder(userId);

        // 注文結果と在庫を確認する
        assertEquals(100L, response.orderId());
        assertEquals(1000, response.totalPrice());
        assertEquals(1, response.items().size());
        assertEquals("テスト商品", response.items().get(0).productName());
        assertEquals(500, response.items().get(0).priceAtPurchase());
        assertEquals(2, response.items().get(0).quantity());
        assertEquals(3, product.getStock());

        // 保存する注文明細の内容を確認する
        ArgumentCaptor<OrderItem> itemCaptor =
                ArgumentCaptor.forClass(OrderItem.class);
        verify(orderItemRepository).save(itemCaptor.capture());

        OrderItem savedItem = itemCaptor.getValue();
        assertEquals(100L, savedItem.getOrder().getId());
        assertEquals(10L, savedItem.getProduct().getId());
        assertEquals("テスト商品", savedItem.getProductNameAtPurchase());
        assertEquals(500, savedItem.getPriceAtPurchase());
        assertEquals(2, savedItem.getQuantity());

        // 注文とカート削除の処理が呼ばれたことを確認する
        verify(orderRepository).save(any(Order.class));
        verify(cartItemRepository).deleteAll(cartItems);
    }
}