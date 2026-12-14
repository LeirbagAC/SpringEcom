package com.gabriel.SpringEcom.service;

import com.gabriel.SpringEcom.dto.CartDTO.CartItemRequestDTO;
import com.gabriel.SpringEcom.dto.CartDTO.CartResponseDTO;
import com.gabriel.SpringEcom.exceptions.InactiveProductException;
import com.gabriel.SpringEcom.exceptions.InsufficientStockException;
import com.gabriel.SpringEcom.exceptions.NotFoundException;
import com.gabriel.SpringEcom.mappers.CartMapper;
import com.gabriel.SpringEcom.model.Cart;
import com.gabriel.SpringEcom.model.CartItem;
import com.gabriel.SpringEcom.model.Product;
import com.gabriel.SpringEcom.repo.CartRepo;
import com.gabriel.SpringEcom.repo.ProductRepo;
import com.gabriel.SpringEcom.repo.UserRepo;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepo cartRepo;
    private final ProductRepo productRepo;
    private final UserRepo userRepo;
    private final CartMapper cartMapper;

    @Transactional(readOnly = true)
    public CartResponseDTO getCart(Long userId, String username, String email) {
        return cartRepo.findByUserId(userId)
                .map(cart -> cartMapper.mapToCartResponseDTO(cart, username, email))
                .orElseGet(() -> new CartResponseDTO(
                        username,
                        email,
                        List.of(),
                        BigDecimal.ZERO
                ));
    }

    @Transactional
    public CartResponseDTO addProduct(CartItemRequestDTO request, Long userId, String username, String email) {

        Product product = productRepo.findById(request.productId())
                .orElseThrow(() -> new NotFoundException("Produto", request.productId()));

        if (!product.isActive()) {
            throw new InactiveProductException(product.getId());
        }

        Cart cart = cartRepo.findByUserId(userId).orElseGet(() -> {
            Cart newCart = new Cart();
            newCart.setUser(userRepo.getReferenceById(userId));
            return cartRepo.save(newCart);
        });

        Optional<CartItem> existingItemOpt = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(product.getId()))
                .findFirst(); //"Assim que o primeiro item passar pelo filtro, pare tudo e me entregue ele"

        // Quantidade total que o carrinho terá após a adição
        int quantityInCart = existingItemOpt.map(CartItem::getQuantity).orElse(0);
        int newQuantity = quantityInCart + request.quantity();

        if (newQuantity > product.getStockQuantity()) {
            throw new InsufficientStockException(
                    product.getName(), product.getStockQuantity(), newQuantity);
        }

        if (existingItemOpt.isPresent()) {
            existingItemOpt.get().setQuantity(newQuantity);
        } else {
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setQuantity(request.quantity());
            cart.getItems().add(newItem);
        }

        return cartMapper.mapToCartResponseDTO(cartRepo.save(cart), username, email);
    }

    @Transactional
    public void clearCart(Long userId) {
        cartRepo.findByUserId(userId).ifPresent(cart -> {
            cart.getItems().clear();
            cartRepo.save(cart);
        });
    }

    @Transactional
    public void removeItemFromCart(Long productId, Long userId) {
        Cart cart = cartRepo.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("Item do carrinho", productId));

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Item do carrinho", productId));

        cart.getItems().remove(item);
    }
}
