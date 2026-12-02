package com.example.backend.controller;

import com.example.backend.dto.AddToCartRequest;
import com.example.backend.entity.CartItem;
import com.example.backend.service.CartItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartItemController {

    private final CartItemService cartItemService;

    // 1. ユーザーのカート一覧を取得（GET http://localhost:8080/api/cart/user/1）
    @GetMapping("/user/{userId}")
    public List<CartItem> getCartItems(@PathVariable("userId") Long userId) {
        return cartItemService.getCartItemsByUserId(userId);
    }

    // 2. カートに商品を追加（POST http://localhost:8080/api/cart）
    @PostMapping
    public CartItem addToCart(@RequestBody AddToCartRequest request) {
        return cartItemService.addToCart(request);
    }

    // 3. カート明細の数量を変更（PUT http://localhost:8080/api/cart/1?quantity=3）
    @PutMapping("/{cartItemId}")
    public CartItem updateQuantity(
            @PathVariable("cartItemId") Long cartItemId,
            @RequestParam("quantity") Integer quantity) {
        return cartItemService.updateQuantity(cartItemId, quantity);
    }

    // 4. カートから商品を削除（DELETE http://localhost:8080/api/cart/1）
    @DeleteMapping("/{cartItemId}")
    public void removeCartItem(@PathVariable("cartItemId") Long cartItemId) {
        cartItemService.removeCartItem(cartItemId);
    }
}
