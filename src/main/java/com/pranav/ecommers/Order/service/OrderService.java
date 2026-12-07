package com.pranav.ecommers.Order.service;

import com.pranav.ecommers.Order.DTO.OrderResponse;
import com.pranav.ecommers.Order.OrderItem;
import com.pranav.ecommers.Order.OrderItemDTO;
import com.pranav.ecommers.Order.OrderStatus;
import com.pranav.ecommers.Order.entity.Order;
import com.pranav.ecommers.Order.repository.OrderRepository;
import com.pranav.ecommers.exception.InsufficientStockException;
import com.pranav.ecommers.product.repository.ProductRepository;
import com.pranav.ecommers.user.entity.User;
import com.pranav.ecommers.user.repository.UserRepository;
import com.pranav.ecommers.userCart.entity.CartItem;
import com.pranav.ecommers.userCart.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class OrderService {
    private final CartService cartService;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    @Transactional
    public Optional<OrderResponse> createOrder(String userEmail) {
        //Validate for cart Item
        List<CartItem> cartItems = cartService.getCart(userEmail);
        if(cartItems.isEmpty()) {
            return Optional.empty();
        }
        //Validate for user also
        Optional<User> userOptional = userRepository.findByEmail(userEmail);
        if(userOptional.isEmpty()){
        return Optional.empty();
        }
        // Validate and reduce stock for every cart item
        for (CartItem item : cartItems) {
            int updatedRows = productRepository.reduceStock(
                    item.getProduct().getId(),
                    item.getQuantity()
            );

            if (updatedRows == 0) {
                throw new InsufficientStockException(
                        "Insufficient stock for product: "
                                + item.getProduct().getName()
                );
            }
        }
        User user = userOptional.get();
        // Calculate the total price
        BigDecimal totalPrice = cartItems.stream()
                .map(CartItem::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        //Create the Order
        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.CONFIRMED);
        order.setTotalAmount(totalPrice);

        List<OrderItem> orderItems = cartItems.stream()
                .map(item -> new OrderItem(
                        null,
                        item.getProduct(),
                        order,
                        item.getQuantity(),
                        item.getProduct().getPrice()
                                )).toList();
        order.setItems(orderItems);
        Order savedOrder =  orderRepository.save(order);
        // Clear the Cart
        cartService.clearCart(userEmail);
        return Optional.of(mapToOrderResponse(savedOrder));
    }

    private OrderResponse mapToOrderResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getItems().stream()
                        .map(orderItem -> new OrderItemDTO(
                                orderItem.getId(),
                                orderItem.getProoduct().getId(),
                                orderItem.getQuantity(),
                                orderItem.getPrice(),
                                orderItem.getPrice().multiply(new BigDecimal(orderItem.getQuantity()))
                        )).toList(),
                order.getCreatedAt()
        );
    }
}
