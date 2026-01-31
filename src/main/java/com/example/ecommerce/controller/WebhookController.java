package com.example.ecommerce.controller;

import com.example.ecommerce.dto.WebhookRequest;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.OrderStatus;
import com.example.ecommerce.model.Payment;
import com.example.ecommerce.model.PaymentStatus;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks")
public class WebhookController {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private OrderRepository orderRepository;

    @PostMapping("/payment")
    public void handlePaymentWebhook(@RequestBody WebhookRequest request) {

        // convert String → Long
        Long orderId = Long.parseLong(request.getOrderId());

        // convert String → Enum safely
        PaymentStatus paymentStatus;
        try {
            paymentStatus = PaymentStatus.valueOf(request.getStatus().toUpperCase());
        } catch (Exception e) {
            return; // invalid status, ignore webhook
        }

        // -------- PAYMENT --------
        Payment payment = paymentRepository.findByOrderId(orderId).orElse(null);
        if (payment != null) {
            payment.setStatus(paymentStatus);
            paymentRepository.save(payment);
        }

        // -------- ORDER --------
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order != null) {
            if (paymentStatus == PaymentStatus.SUCCESS) {
                order.setStatus(OrderStatus.PAID);
            } else {
                order.setStatus(OrderStatus.PAYMENT_FAILED); // must exist in enum
            }
            orderRepository.save(order);
        }
    }
}
