package com.spring.payment_paypal_integration.Request;


import lombok.Data;
import java.math.BigDecimal;

@Data
public class PaymentRequest {
    private String orderId;
    private BigDecimal amount;
    private String currency;
    private String productName;
}