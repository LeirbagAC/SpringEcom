package com.gabriel.SpringEcom.service;

import com.gabriel.SpringEcom.exceptions.EmptyCartException;
import com.gabriel.SpringEcom.exceptions.InactiveProductException;
import com.gabriel.SpringEcom.exceptions.NotFoundException;
import com.gabriel.SpringEcom.mappers.OrderMapper;
import com.gabriel.SpringEcom.model.*;
import com.gabriel.SpringEcom.dto.OrderDTO.OrderResponseDTO;
import com.gabriel.SpringEcom.model.enums.OrderStatus;
import com.gabriel.SpringEcom.repo.CartRepo;
import com.gabriel.SpringEcom.repo.OrderRepo;
import com.gabriel.SpringEcom.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepo orderRepo;
    private final CartRepo cartRepo;
    private final UserRepo userRepo;
    private final OrderMapper orderMapper;
    private final StockReservationService stockReservationService;

    @Transactional
    public OrderResponseDTO placeOrder(Long userId, String username, String email) {
        Cart cart = cartRepo.findByUserId(userId)
                .filter(c -> !c.getItems().isEmpty())
                .orElseThrow(EmptyCartException::new);

        Order order = new Order();
        String orderId = "ORD" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        order.setOrderId(orderId);
        order.setEmail(email);
        order.setCustomName(username);
        order.setStatus(OrderStatus.CREATED);
        order.setOrderDate(LocalDate.now());
        order.setUser(userRepo.getReferenceById(userId));

        List<OrderItem> orderItems = new ArrayList<>();
        for(CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();

            if(!product.isActive()) throw new InactiveProductException(product.getId());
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
        Order savedOrder =  orderRepo.save(order);
        cart.getItems().clear();

        return orderMapper.toOrderResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponseDTO> getAllOrderResponses(Long userId, Pageable pageable) {
        return orderRepo.findByUserId(userId, pageable)
                .map(orderMapper::toOrderResponse);
    }
}
