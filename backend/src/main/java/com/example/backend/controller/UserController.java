package com.example.backend.controller;

import com.example.backend.entity.User;
import com.example.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // ユーザー一覧取得（GET http://localhost:8080/api/users）
    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    // ユーザー詳細取得（GET http://localhost:8080/api/users/{id}）
    @GetMapping("/{id}")
    public User getUserById(@PathVariable("id") Long id) {
        return userService.getUserById(id);
    }

    // 新規ユーザー登録（POST http://localhost:8080/api/users）
    @PostMapping
    public User createUser(@RequestBody User user) {
        return userService.createUser(user);
    }
}
