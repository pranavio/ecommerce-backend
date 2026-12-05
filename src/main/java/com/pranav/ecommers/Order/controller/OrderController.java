package com.pranav.ecommers.Order.controller;

import com.pranav.ecommers.Order.DTO.OrderResponse;
import com.pranav.ecommers.Order.service.OrderService;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("api/orders")
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> crateOrder(
            @AuthenticationPrincipal UserDetails userDetails
            ){
        String userEmail = userDetails.getUsername();
    return orderService.createOrder(userEmail)
            .map(orderResponse -> new ResponseEntity<>(orderResponse, HttpStatus.CREATED))
            .orElseGet(() -> ResponseEntity.badRequest().build());

    }
}
