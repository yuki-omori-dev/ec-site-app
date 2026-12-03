package com.example.backend.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name="order_items")
@Data
public class OrderItem {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="order_id", nullable=false) //DB上の外部キー列の名前
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="product_id", nullable=false)  //DB上の外部キー列の名前
    private Product product;

    @Column(nullable = false)
    private Integer priceAtPurchase; //購入時の価格を保存するためのフィールド

    @Column(nullable = false)
    private String productNameAtPurchase; //購入時の製品名を保存するためのフィールド

    @Column(nullable=false)
    private Integer quantity;
}
