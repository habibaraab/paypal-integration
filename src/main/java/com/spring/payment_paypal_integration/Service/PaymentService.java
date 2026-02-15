package com.spring.payment_paypal_integration.Service;

import com.spring.payment_paypal_integration.Request.PaymentRequest;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import com.stripe.net.RequestOptions;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    public String createStripeSession(PaymentRequest request) throws StripeException {
        long amountInMinorUnits = request.getAmount().multiply(new java.math.BigDecimal(100)).longValue();

        // Checkout Session
        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl("http://localhost:8080/success.html")
                .setCancelUrl("http://localhost:8080/cancel.html")
                .addLineItem(SessionCreateParams.LineItem.builder()
                        .setQuantity(1L)
                        .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                                .setCurrency(request.getCurrency())
                                .setUnitAmount(amountInMinorUnits)
                                .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                        .setName(request.getProductName())
                                        .build())
                                .build())
                        .build())
                .putMetadata("order_id", request.getOrderId()) // بنخزن الـ ID عشان يرجعلنا في الـ Webhook
                .build();

        //  Idempotency
        RequestOptions options = RequestOptions.builder()
                .setIdempotencyKey("idemp_order_" + request.getOrderId())
                .build();

        Session session = Session.create(params, options);
        return session.getUrl();
    }
}