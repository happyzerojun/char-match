package com.charmatch.order;

/**
 * 결제사 승인 호출을 감싼다. 지금은 목업만 있다.
 * 사업자등록(2027-03 이후) 뒤 토스페이먼츠 테스트 키 구현체로 바꾼다.
 */
public interface PaymentGateway {
    /** 승인에 실패하면 예외를 던진다. */
    void confirm(String paymentKey, String orderId, int amount);
}
