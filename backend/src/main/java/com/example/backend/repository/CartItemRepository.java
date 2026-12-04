package com.example.backend.repository;

import com.example.backend.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    // 指定したユーザーIDのカート明細をすべて取得する
    List<CartItem> findByUserId(Long userId);

    // 指定したユーザーIDのカート明細をIDの昇順で取得する
    List<CartItem> findByUserIdOrderByIdAsc(Long userId);

    // 指定したユーザIDと商品IDの組み合わせがすでにカートにあるか検索する
    Optional<CartItem> findByUserIdAndProductId(Long userId, Long productId);
}
