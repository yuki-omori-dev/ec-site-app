package com.example.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name="orders")
@Data
public class Order {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="user_id", nullable=false)
    private User user;

    @Column(nullable=false)
    private Integer totalPrice;

    @Column(nullable = false)
    private String status; //注文の状態（例：処理中、発送済み、キャンセルなど）

    @Column(updatable=false)
    private LocalDateTime orderedAt;

    @PrePersist
    protected void onCreate(){
        this.orderedAt = LocalDateTime.now();
        if(this.status==null){
            this.status="ORDERED";
        }
    }
}