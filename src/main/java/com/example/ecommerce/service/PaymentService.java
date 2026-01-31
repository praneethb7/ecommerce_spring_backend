package com.example.ecommerce.service;

import com.example.ecommerce.dto.CreatePaymentRequest;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.OrderStatus;
import com.example.ecommerce.model.Payment;
import com.example.ecommerce.model.PaymentStatus;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final EmailService emailService;

    // CREATE PAYMENT
    public Payment createPayment(CreatePaymentRequest request) {

        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        Payment payment = new Payment();
        payment.setOrderId(order.getId());
        payment.setAmount(request.getAmount());
        // Fixed: Changed PENDING to CREATED (PENDING doesn't exist in PaymentStatus enum)
        payment.setStatus(PaymentStatus.CREATED);

        return paymentRepository.save(payment);
    }

    // PAYMENT SUCCESS
    public Payment success(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        payment.setStatus(PaymentStatus.SUCCESS);

        Order order = orderRepository.findById(payment.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Fixed: Changed CONFIRMED to PAID (CONFIRMED doesn't exist in OrderStatus enum)
        order.setStatus(OrderStatus.PAID);
        orderRepository.save(order);

        // Fixed: Changed sendPaymentConfirmation to sendPaymentSuccessEmail with orderId parameter
        emailService.sendPaymentSuccessEmail("customer@test.com", order.getId());

        return paymentRepository.save(payment);
    }

    // PAYMENT FAILED
    public Payment fail(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        payment.setStatus(PaymentStatus.FAILED);

        // Also update order status to PAYMENT_FAILED
        Order order = orderRepository.findById(payment.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(OrderStatus.PAYMENT_FAILED);
        orderRepository.save(order);

        return paymentRepository.save(payment);
    }
}