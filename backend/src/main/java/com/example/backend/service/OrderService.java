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
import com.example.backend.repository.UserRepository;
import com.example.backend.dto.OrderSummaryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;

    @Transactional
    public OrderResponse createOrder(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("ユーザーIDを指定してください");
        }

        // 1. ユーザーとカートを取得する
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "ユーザーが見つかりません。ID: " + userId
                ));

        List<CartItem> cartItems = cartItemRepository.findByUserId(userId);

        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("カートが空です");
        }

        // 2. 注文時点の在庫と数量を確認し、合計金額を計算する
        int totalPrice = 0;

        try {
            for (CartItem cartItem : cartItems) {
                Product product = cartItem.getProduct();
                Integer quantity = cartItem.getQuantity();

                if (quantity == null || quantity <= 0) {
                    throw new IllegalArgumentException(
                            "商品の数量は1個以上である必要があります。商品ID: " + product.getId()
                    );
                }

                if (product.getPrice() == null || product.getPrice() < 0) {
                    throw new IllegalArgumentException(
                            "商品の価格が不正です。商品ID: " + product.getId()
                    );
                }

                if (product.getStock() == null || product.getStock() < quantity) {
                    throw new IllegalArgumentException(
                            "在庫が不足しています。商品ID: " + product.getId()
                    );
                }

                int itemTotal = Math.multiplyExact(product.getPrice(), quantity);
                totalPrice = Math.addExact(totalPrice, itemTotal);
            }
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("注文金額が大きすぎます", ex);
        }

        // 3. 注文を保存する
        Order order = new Order();
        order.setUser(user);
        order.setTotalPrice(totalPrice);

        // status と orderedAt は Order の @PrePersist で設定される
        order = orderRepository.save(order);

        // 4. カートの内容から注文明細を作り、在庫を減らす
        List<OrderResponse.Item> responseItems = new ArrayList<>();

        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();
            int quantity = cartItem.getQuantity();

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setProductNameAtPurchase(product.getName());
            orderItem.setPriceAtPurchase(product.getPrice());
            orderItem.setQuantity(quantity);

            orderItemRepository.save(orderItem);

            product.setStock(product.getStock() - quantity);

            responseItems.add(new OrderResponse.Item(
                    product.getId(),
                    orderItem.getProductNameAtPurchase(),
                    orderItem.getPriceAtPurchase(),
                    quantity
            ));
        }

        // 5. 注文済みのカート明細を削除する
        cartItemRepository.deleteAll(cartItems);

        return new OrderResponse(
                order.getId(),
                order.getTotalPrice(),
                order.getStatus(),
                order.getOrderedAt(),
                responseItems
        );
    }

    // リポジトリから注文を取得し、mapでDTO(OrderSummaryResponse)に変換して返す
    @Transactional(readOnly = true)
    public List<OrderSummaryResponse> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserIdOrderByIdDesc(userId)
                .stream()
                .map(order -> new OrderSummaryResponse(
                        order.getId(),
                        order.getTotalPrice(),
                        order.getStatus(),
                        order.getOrderedAt()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderDetail(Long orderId, Long userId) {
        // 注文を取得する
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "注文が見つかりません。ID: " + orderId
                ));

        // 指定されたユーザーの注文か確認する
        if (!order.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("この注文を表示できません");
        }

        // 注文に紐づく明細を取得する
        List<OrderItem> orderItems = orderItemRepository.findByOrderId(orderId);

        // 注文明細をレスポンス用の DTO に変換する
        List<OrderResponse.Item> items = orderItems.stream()
                .map(orderItem -> new OrderResponse.Item(
                        orderItem.getProduct().getId(),
                        orderItem.getProductNameAtPurchase(),
                        orderItem.getPriceAtPurchase(),
                        orderItem.getQuantity()
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getTotalPrice(),
                order.getStatus(),
                order.getOrderedAt(),
                items
        );
    }
}