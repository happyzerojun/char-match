package com.charmatch.order;

import com.charmatch.common.ApiException;
import org.springframework.stereotype.Component;

/** 실제 돈이 움직이지 않는 목업. "mock_"으로 시작하는 결제키만 승인한다. */
@Component
public class MockPaymentGateway implements PaymentGateway {
    @Override
    public void confirm(String paymentKey, String orderId, int amount) {
        if (paymentKey == null || !paymentKey.startsWith("mock_") || paymentKey.length() > 64) {
            throw ApiException.badRequest("PAYMENT_REJECTED", "목업 결제키가 올바르지 않아요.");
        }
    }
}
