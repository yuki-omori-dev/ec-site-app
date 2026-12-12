package com.example.backend.service;

import com.example.backend.repository.CartItemRepository;
import com.example.backend.repository.OrderItemRepository;
import com.example.backend.repository.OrderRepository;
import com.example.backend.repository.ProductRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.entity.CartItem;
import com.example.backend.entity.Product;
import com.example.backend.entity.User;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.dao.InvalidDataAccessApiUsageException;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doAnswer;

@SpringBootTest
@ActiveProfiles("test")
class OrderServiceRollbackIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @MockitoSpyBean
    private CartItemRepository cartItemRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Long[] createTestData() {
        TransactionTemplate transaction = new TransactionTemplate(transactionManager);

        return transaction.execute(status -> {
            User user = new User();
            user.setName("テストユーザー");
            user.setEmail("rollback-test@example.com");
            user.setPassword("test-password");
            user = userRepository.save(user);

            Product product = new Product();
            product.setName("テスト商品");
            product.setPrice(500);
            product.setStock(5);
            product = productRepository.save(product);

            CartItem cartItem = new CartItem();
            cartItem.setUser(user);
            cartItem.setProduct(product);
            cartItem.setQuantity(2);
            cartItemRepository.save(cartItem);

            return new Long[]{user.getId(), product.getId()};
        });
    }

    @Test
    void 注文途中でエラーが起きたらDBの変更をロールバックする() {
        // 別のトランザクションで、注文前のデータを保存・確定する
        Long[] ids = createTestData();
        Long userId = ids[0];
        Long productId = ids[1];

        // カート削除の直前に、変更をDBに送り、意図的にエラーを発生させる
        doAnswer(invocation -> {
            entityManager.flush();

            Integer orderCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM orders WHERE user_id = ?",
                    Integer.class,
                    userId
            );

            Integer itemCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM order_items oi " +
                            "JOIN orders o ON oi.order_id = o.id " +
                            "WHERE o.user_id = ?",
                    Integer.class,
                    userId
            );

            Integer stock = jdbcTemplate.queryForObject(
                    "SELECT stock FROM products WHERE id = ?",
                    Integer.class,
                    productId
            );

            // エラー発生前に変更がDBへ送られたことを確認する
            assertEquals(1, orderCount);
            assertEquals(1, itemCount);
            assertEquals(3, stock);

            throw new InvalidDataAccessApiUsageException("テスト用のエラー");
        }).when(cartItemRepository).deleteAll(anyList());

        // 注文処理を呼び出し、意図したエラーが発生することを確認する
        // orderService.createOrder(userId)の中で、cartItemRepository.deleteAll()が呼ばれると、上記のdoAnswerが実行され、エラーが発生する
        InvalidDataAccessApiUsageException exception = assertThrows(
                InvalidDataAccessApiUsageException.class,
                () -> orderService.createOrder(userId)
        );

        assertEquals("テスト用のエラー", exception.getMessage());

        // 注文処理の終了後、別のトランザクションでDBを確認する
        TransactionTemplate transaction = new TransactionTemplate(transactionManager);

        transaction.executeWithoutResult(status -> {
            assertTrue(orderRepository.findByUserIdOrderByIdDesc(userId).isEmpty());

            Integer itemCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM order_items oi " +
                            "JOIN orders o ON oi.order_id = o.id " +
                            "WHERE o.user_id = ?",
                    Integer.class,
                    userId
            );
            assertEquals(0, itemCount);

            Product product = productRepository.findById(productId).orElseThrow();
            assertEquals(5, product.getStock());

            var cartItems = cartItemRepository.findByUserId(userId);
            assertEquals(1, cartItems.size());
            assertEquals(2, cartItems.get(0).getQuantity());
        });
    }
}