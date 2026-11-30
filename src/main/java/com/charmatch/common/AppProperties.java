package com.charmatch.common;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Payment payment, Admin admin) {
    public enum PaymentMode { MOCK, FAKE_DOOR }

    public record Payment(PaymentMode mode, int amount) {}

    public record Admin(String token) {}
}
