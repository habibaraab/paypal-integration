package com.spring.payment_paypal_integration.controller;

import com.spring.payment_paypal_integration.Request.PaymentRequest;
import com.spring.payment_paypal_integration.Service.PaymentService;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.StripeObject;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    @Value("${stripe.api.webhook-secret}")
    private String endpointSecret;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/create-session")
    public ResponseEntity<String> createSession(@RequestBody PaymentRequest request) {
        try {
            String url = paymentService.createStripeSession(request);
            return ResponseEntity.ok(url);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> handleStripeWebhook(@RequestBody String payload,
                                                      @RequestHeader("Stripe-Signature") String sigHeader) {
        Event event;
        try {
            event = Webhook.constructEvent(payload, sigHeader, endpointSecret);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Webhook Error");
        }

        if ("checkout.session.completed".equals(event.getType())) {
            EventDataObjectDeserializer dataObjectDeserializer = event.getDataObjectDeserializer();

            Optional<StripeObject> stripeObject = dataObjectDeserializer.getObject();

            if (stripeObject.isPresent() && stripeObject.get() instanceof Session session) {
                handleSuccessPayment(session);
            } else {

                System.out.println(" Deserialization failed, attempting manual parse...");
                try {
                    Session session = com.stripe.net.ApiResource.GSON.fromJson(dataObjectDeserializer.getRawJson(), Session.class);
                    handleSuccessPayment(session);
                } catch (Exception e) {
                    System.err.println("Manual parse failed: " + e.getMessage());
                }
            }
        }
        return ResponseEntity.ok("Received");
    }

    private void handleSuccessPayment(Session session) {
        String orderId = session.getMetadata().get("order_id");
        System.out.println("✅ Success! Order ID: " + orderId);
    }


}