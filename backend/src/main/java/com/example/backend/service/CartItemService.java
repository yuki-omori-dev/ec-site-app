package com.example.backend.service;

import com.example.backend.dto.AddToCartRequest;
import com.example.backend.entity.CartItem;
import com.example.backend.entity.Product;
import com.example.backend.entity.User;
import com.example.backend.repository.CartItemRepository;
import com.example.backend.repository.ProductRepository;
import com.example.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartItemService {

    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    // 1. 特定ユーザーのカート一覧を取得する (昇順にソート)
    @Transactional(readOnly = true)
    public List<CartItem> getCartItemsByUserId(Long userId)
    {
        return cartItemRepository.findByUserIdOrderByIdAsc(userId);
    }

    // 2. カートに商品を追加する（既に入っていれば数量を足し算する）
    @Transactional
    public CartItem addToCart(AddToCartRequest request) {
        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new IllegalArgumentException("数量は1個以上を指定してください");
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません。ID: " + request.getUserId()));

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("商品が見つかりません。ID: " + request.getProductId()));

        // すでに同じ商品がカートにあるか確認
        Optional<CartItem> existingItemOpt = cartItemRepository.findByUserIdAndProductId(user.getId(), product.getId());

        if (existingItemOpt.isPresent()) {
            // 既にある場合は数量を合算して在庫チェック
            CartItem existingItem = existingItemOpt.get();
            int newQuantity = existingItem.getQuantity() + request.getQuantity();
            if (product.getStock() < newQuantity) {
                throw new IllegalArgumentException("在庫が不足しています（現在の在庫数: " + product.getStock() + "）");
            }
            existingItem.setQuantity(newQuantity);
            return cartItemRepository.save(existingItem);
        } else {
            // 新規追加の場合は在庫チェックして新規保存
            if (product.getStock() < request.getQuantity()) {
                throw new IllegalArgumentException("在庫が不足しています（現在の在庫数: " + product.getStock() + "）");
            }
            CartItem newItem = new CartItem();
            newItem.setUser(user);
            newItem.setProduct(product);
            newItem.setQuantity(request.getQuantity());
            return cartItemRepository.save(newItem);
        }
    }

    // 3. カート内の商品数量を変更する
    @Transactional
    public CartItem updateQuantity(Long cartItemId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("数量は1個以上を指定してください");
        }
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new IllegalArgumentException("カート明細が見つかりません。ID: " + cartItemId));

        if (cartItem.getProduct().getStock() < quantity) {
            throw new IllegalArgumentException("在庫が不足しています（現在の在庫数: " + cartItem.getProduct().getStock() + "）");
        }
        cartItem.setQuantity(quantity);
        return cartItemRepository.save(cartItem);
    }

    // 4. カートから商品を削除する
    @Transactional
    public void removeCartItem(Long cartItemId) {
        if (!cartItemRepository.existsById(cartItemId)) {
            throw new IllegalArgumentException("カート明細が見つかりません。ID: " + cartItemId);
        }
        cartItemRepository.deleteById(cartItemId);
    }
}
