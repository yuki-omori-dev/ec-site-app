package com.example.backend.dto;

import java.time.LocalDateTime;
import java.util.List;

// recordは特殊なクラスの宣言。中身を書き換えられないデータ専用のクラスを1行で定義する書き方
// コンストラクタやゲッターを裏側で自動生成してくれる
public record OrderResponse(
        Long orderId,
        Integer totalPrice,
        String status,
        LocalDateTime orderedAt,
        List<Item> items
) {
    public record Item(
            Long productId,
            String productName,
            Integer priceAtPurchase,
            Integer quantity
    ) {
    }
}