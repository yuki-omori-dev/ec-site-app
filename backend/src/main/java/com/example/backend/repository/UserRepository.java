package com.example.backend.repository;

import com.example.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

//import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // メールアドレスでユーザーを検索する（Spring Data JPAがメソッド名からSQLを自動生成）
    //Optional<User> findByEmail(String email);

    // そのメールアドレスがすでに登録済みかを判定する (Spring Data JPAがメソッド名からSQLを自動生成)
    boolean existsByEmail(String email);
}

