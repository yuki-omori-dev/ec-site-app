package com.example.backend.repository;

import com.example.backend.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

//import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // 指定したユーザーの注文履歴を取得する
    //List<Order> findByUserId(Long userId);
}