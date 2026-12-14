package com.gabriel.SpringEcom.controller;

import com.gabriel.SpringEcom.dto.OrderDTO.OrderResponseDTO;
import com.gabriel.SpringEcom.security.UserPrincipal;
import com.gabriel.SpringEcom.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("place")
    public ResponseEntity<OrderResponseDTO> placeOrder(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        OrderResponseDTO orderResponseDTO = orderService.placeOrder(
                userPrincipal.getUserId(), userPrincipal.getDisplayName(), userPrincipal.getEmail());
        return new ResponseEntity<>(orderResponseDTO, HttpStatus.CREATED);
    }

    @GetMapping("all")
    public PagedModel<OrderResponseDTO> getAllOrderResponses(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @ParameterObject @PageableDefault(size = 20, sort = "orderDate") Pageable pageable) {
        return new PagedModel<>(orderService.getAllOrderResponses(userPrincipal.getUserId(), pageable));
    }

}