package com.example.backend.service;

import com.example.backend.dto.OrderResponse;
import com.example.backend.entity.CartItem;
import com.example.backend.entity.Order;
import com.example.backend.entity.OrderItem;
import com.example.backend.entity.Product;
import com.example.backend.entity.User;
import com.example.backend.repository.CartItemRepository;
import com.example.backend.repository.OrderItemRepository;
import com.example.backend.repository.OrderRepository;
import com.example.backend.repository.ProductRepository;
import com.example.backend.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
class OrderServiceIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    @Transactional
    void 注文すると注文明細が保存され在庫が減りカートが空になる() {
        // テスト用のユーザーと商品を保存する
        User user = new User();
        user.setName("テストユーザー");
        user.setEmail("order-test@example.com");
        user.setPassword("test-password");
        user = userRepository.save(user);

        Product product = new Product();
        product.setName("テスト商品");
        product.setPrice(500);
        product.setStock(5);
        product = productRepository.save(product);

        // 商品を2個カートに入れる
        CartItem cartItem = new CartItem();
        cartItem.setUser(user);
        cartItem.setProduct(product);
        cartItem.setQuantity(2);
        cartItemRepository.save(cartItem);

        Long userId = user.getId();
        Long productId = product.getId();

        // 実際の注文処理を呼び出す
        OrderResponse response = orderService.createOrder(userId);
        Long orderId = response.orderId();

        // 変更をDBに反映し、JPAが保持しているデータを一度クリアする
        entityManager.flush();
        entityManager.clear();

        // DBから注文を取得して確認する
        Order savedOrder = orderRepository.findById(orderId).orElseThrow();
        assertEquals(userId, savedOrder.getUser().getId());
        assertEquals(1000, savedOrder.getTotalPrice());
        assertEquals("ORDERED", savedOrder.getStatus());
        assertNotNull(savedOrder.getOrderedAt());

        // DBから注文明細を取得して確認する
        List<OrderItem> savedItems = orderItemRepository.findByOrderId(orderId);
        assertEquals(1, savedItems.size());

        OrderItem savedItem = savedItems.get(0);
        assertEquals(productId, savedItem.getProduct().getId());
        assertEquals("テスト商品", savedItem.getProductNameAtPurchase());
        assertEquals(500, savedItem.getPriceAtPurchase());
        assertEquals(2, savedItem.getQuantity());

        // DBから在庫を取得して確認する
        Product savedProduct = productRepository.findById(productId).orElseThrow();
        assertEquals(3, savedProduct.getStock());

        // カートが空になったことを確認する
        assertTrue(cartItemRepository.findByUserId(userId).isEmpty());
    }
}