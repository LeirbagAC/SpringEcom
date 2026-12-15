package com.gabriel.SpringEcom.service;

import com.gabriel.SpringEcom.exceptions.EmptyCartException;
import com.gabriel.SpringEcom.exceptions.InactiveProductException;
import com.gabriel.SpringEcom.exceptions.OrderCreationException;
import com.gabriel.SpringEcom.mappers.OrderMapper;
import com.gabriel.SpringEcom.model.*;
import com.gabriel.SpringEcom.dto.OrderDTO.OrderResponseDTO;
import com.gabriel.SpringEcom.model.enums.OrderStatus;
import com.gabriel.SpringEcom.repo.CartRepo;
import com.gabriel.SpringEcom.repo.OrderRepo;
import com.gabriel.SpringEcom.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final int MAX_CODE_GENERATION_ATTEMPTS = 3;
    private static final int MYSQL_DUPLICATE_ENTRY_CODE = 1062;

    private final OrderRepo orderRepo;
    private final CartRepo cartRepo;
    private final UserRepo userRepo;
    private final OrderMapper orderMapper;
    private final StockReservationService stockReservationService;
    private final OrderCodeGenerator orderCodeGenerator;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;

    public OrderResponseDTO placeOrder(Long userId, String username, String email) {
        for (int attempt = 1; attempt <= MAX_CODE_GENERATION_ATTEMPTS; attempt++) {
            try {
                OrderResponseDTO response = transactionTemplate.execute(
                        status -> executePlaceOrder(userId, username, email)
                );
                return Objects.requireNonNull(response, "Resposta do pedido não pode ser nula.");
            } catch (DataIntegrityViolationException ex) {
                if (!isDuplicateKeyViolation(ex) || attempt == MAX_CODE_GENERATION_ATTEMPTS) {
                    throw new OrderCreationException(ex);
                }
            }
        }
        throw new OrderCreationException(new IllegalStateException("Limite de tentativas excedido."));
    }

    @Transactional(readOnly = true)
    public Page<OrderResponseDTO> getAllOrderResponses(Long userId, Pageable pageable) {
        return orderRepo.findByUserId(userId, pageable)
                .map(orderMapper::toOrderResponse);
    }

    // Métodos auxiliares
    private OrderResponseDTO executePlaceOrder(Long userId, String username, String email) {
        Cart cart = cartRepo.findByUserId(userId)
                .filter(c -> !c.getItems().isEmpty())
                .orElseThrow(EmptyCartException::new);

        Order order = new Order();
        order.setOrderId(orderCodeGenerator.generate());
        order.setEmail(email);
        order.setCustomName(username);
        order.setStatus(OrderStatus.CREATED);
        order.setOrderDate(LocalDate.now(clock));
        order.setUser(userRepo.getReferenceById(userId));

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();

            if (!product.isActive()) {
                throw new InactiveProductException(product.getId());
            }
            stockReservationService.reserve(product.getId(), cartItem.getQuantity());

            OrderItem orderItem = OrderItem.builder()
                    .product(product)
                    .quantity(cartItem.getQuantity())
                    .totalPrice(product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())))
                    .order(order)
                    .build();

            orderItems.add(orderItem);
        }

        order.setOrderItems(orderItems);
        Order savedOrder = orderRepo.saveAndFlush(order);
        cart.getItems().clear();

        return orderMapper.toOrderResponse(savedOrder);
    }

    private boolean isDuplicateKeyViolation(Throwable throwable) {
        Throwable current = throwable;
        while (current != null) {
            if (current instanceof SQLException sqlEx && sqlEx.getErrorCode() == MYSQL_DUPLICATE_ENTRY_CODE) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}
