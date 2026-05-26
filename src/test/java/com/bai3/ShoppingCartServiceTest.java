package com.bai3;

import com.bai3.entity.CartItem;
import com.bai3.entity.Product;
import com.bai3.entity.ShoppingCart;
import com.bai3.repository.CartRepository;
import com.bai3.repository.ProductRepository;
import com.bai3.service.ShoppingCartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ShoppingCartServiceTest {

    private ProductRepository productRepository;

    private CartRepository cartRepository;

    private ShoppingCartService shoppingCartService;

    @BeforeEach
    void setUp() {

        productRepository = mock(ProductRepository.class);

        cartRepository = mock(CartRepository.class);

        shoppingCartService =
                new ShoppingCartService(
                        productRepository,
                        cartRepository);
    }

    // 1. Happy Path - thêm sản phẩm
    @Test
    void shouldAddProductToCartSuccessfully() {

        Product product =
                new Product("P01", "Laptop", 1000, 10);

        ShoppingCart cart =
                new ShoppingCart("U01",
                        new ArrayList<>());

        when(productRepository.findById("P01"))
                .thenReturn(Optional.of(product));

        when(cartRepository.findByUserId("U01"))
                .thenReturn(Optional.of(cart));

        shoppingCartService
                .addProductToCart("U01", "P01", 2);

        verify(cartRepository).save(cart);
    }

    // 2. Happy Path - cập nhật số lượng
    @Test
    void shouldUpdateProductQuantitySuccessfully() {

        Product product =
                new Product("P01", "Laptop", 1000, 10);

        CartItem item =
                new CartItem(product, 2);

        ShoppingCart cart =
                new ShoppingCart("U01",
                        new ArrayList<>());

        cart.getItems().add(item);

        when(productRepository.findById("P01"))
                .thenReturn(Optional.of(product));

        when(cartRepository.findByUserId("U01"))
                .thenReturn(Optional.of(cart));

        shoppingCartService
                .updateProductQuantity(
                        "U01",
                        "P01",
                        5);

        assertThat(item.getQuantity())
                .isEqualTo(5);

        verify(cartRepository).save(cart);
    }

    // 3. Happy Path - xóa sản phẩm
    @Test
    void shouldRemoveProductFromCartSuccessfully() {

        Product product =
                new Product("P01", "Laptop", 1000, 10);

        CartItem item =
                new CartItem(product, 2);

        ShoppingCart cart =
                new ShoppingCart("U01",
                        new ArrayList<>());

        cart.getItems().add(item);

        when(cartRepository.findByUserId("U01"))
                .thenReturn(Optional.of(cart));

        shoppingCartService
                .removeProductFromCart(
                        "U01",
                        "P01");

        assertThat(cart.getItems())
                .isEmpty();

        verify(cartRepository).save(cart);
    }

    // 4. quantity <=0
    @Test
    void shouldThrowExceptionWhenQuantityInvalid() {

        assertThatThrownBy(() ->
                shoppingCartService
                        .addProductToCart(
                                "U01",
                                "P01",
                                0))
                .isInstanceOf(
                        IllegalArgumentException.class)
                .hasMessage(
                        "Số lượng phải lớn hơn 0");
    }

    // 5. sản phẩm không tồn tại
    @Test
    void shouldThrowExceptionWhenProductNotFound() {

        when(productRepository.findById("P01"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                shoppingCartService
                        .addProductToCart(
                                "U01",
                                "P01",
                                1))
                .isInstanceOf(
                        IllegalArgumentException.class)
                .hasMessage(
                        "Không tìm thấy sản phẩm");
    }

    // 6. vượt tồn kho
    @Test
    void shouldThrowExceptionWhenStockNotEnough() {

        Product product =
                new Product("P01", "Laptop", 1000, 3);

        when(productRepository.findById("P01"))
                .thenReturn(Optional.of(product));

        assertThatThrownBy(() ->
                shoppingCartService
                        .addProductToCart(
                                "U01",
                                "P01",
                                10))
                .isInstanceOf(
                        IllegalStateException.class)
                .hasMessage(
                        "Không đủ tồn kho");
    }

    // 7. tạo giỏ hàng mới
    @Test
    void shouldCreateNewCartWhenCartNotExists() {

        Product product =
                new Product("P01", "Laptop", 1000, 10);

        when(productRepository.findById("P01"))
                .thenReturn(Optional.of(product));

        when(cartRepository.findByUserId("U01"))
                .thenReturn(Optional.empty());

        shoppingCartService
                .addProductToCart(
                        "U01",
                        "P01",
                        2);

        verify(cartRepository)
                .save(any(ShoppingCart.class));
    }

    // 8. update vượt tồn kho mới
    @Test
    void shouldFailWhenUpdatingQuantityAfterStockReduced() {

        Product product =
                new Product("P01", "Laptop", 1000, 5);

        CartItem item =
                new CartItem(product, 2);

        ShoppingCart cart =
                new ShoppingCart("U01",
                        new ArrayList<>());

        cart.getItems().add(item);

        when(productRepository.findById("P01"))
                .thenReturn(Optional.of(product));

        when(cartRepository.findByUserId("U01"))
                .thenReturn(Optional.of(cart));

        assertThatThrownBy(() ->
                shoppingCartService
                        .updateProductQuantity(
                                "U01",
                                "P01",
                                7))
                .isInstanceOf(
                        IllegalStateException.class)
                .hasMessage(
                        "Không đủ tồn kho");
    }

    // 9. xóa sản phẩm đã bị xóa khỏi hệ thống
    @Test
    void shouldRemoveDeletedProductFromCart() {

        Product product =
                new Product("P01", "Laptop", 1000, 10);

        CartItem item =
                new CartItem(product, 2);

        ShoppingCart cart =
                new ShoppingCart("U01",
                        new ArrayList<>());

        cart.getItems().add(item);

        when(cartRepository.findByUserId("U01"))
                .thenReturn(Optional.of(cart));

        when(productRepository.findById("P01"))
                .thenReturn(Optional.empty());

        shoppingCartService
                .removeProductFromCart(
                        "U01",
                        "P01");

        assertThat(cart.getItems())
                .isEmpty();
    }

    // 10. verify dữ liệu save bằng ArgumentCaptor
    @Test
    void shouldSaveCorrectCartData() {

        Product product =
                new Product("P01", "Laptop", 1000, 10);

        ShoppingCart cart =
                new ShoppingCart("U01",
                        new ArrayList<>());

        when(productRepository.findById("P01"))
                .thenReturn(Optional.of(product));

        when(cartRepository.findByUserId("U01"))
                .thenReturn(Optional.of(cart));

        shoppingCartService
                .addProductToCart(
                        "U01",
                        "P01",
                        3);

        ArgumentCaptor<ShoppingCart> captor =
                ArgumentCaptor.forClass(
                        ShoppingCart.class);

        verify(cartRepository)
                .save(captor.capture());

        ShoppingCart savedCart =
                captor.getValue();

        assertThat(savedCart.getItems())
                .hasSize(1);

        assertThat(savedCart.getItems()
                .get(0)
                .getQuantity())
                .isEqualTo(3);
    }
}
