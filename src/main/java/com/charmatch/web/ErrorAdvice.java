package com.charmatch.web;

import com.charmatch.common.ApiException;
import com.charmatch.web.Dtos.ErrorView;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ErrorAdvice {

    @ExceptionHandler(ApiException.class)
    ResponseEntity<ErrorView> api(ApiException e) {
        return ResponseEntity.status(e.status()).body(new ErrorView(e.code(), e.getMessage()));
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    ResponseEntity<ErrorView> invalid(Exception e) {
        return ResponseEntity.badRequest().body(new ErrorView("INVALID_REQUEST", "요청 형식이 올바르지 않아요."));
    }

    /** 같은 주문을 동시에 승인하거나 같은 결제키가 다른 주문에 쓰인 경우. 다시 조회하면 최종 상태를 볼 수 있다. */
    @ExceptionHandler({ObjectOptimisticLockingFailureException.class, DataIntegrityViolationException.class})
    ResponseEntity<ErrorView> conflict(Exception e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorView("CONFLICT", "동시에 처리 중인 요청이 있어요. 잠시 뒤 다시 확인해 주세요."));
    }
}
