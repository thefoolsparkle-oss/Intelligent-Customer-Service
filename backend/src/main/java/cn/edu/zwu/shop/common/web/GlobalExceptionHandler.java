package cn.edu.zwu.shop.common.web;

import cn.edu.zwu.shop.common.api.ApiResponse;
import cn.edu.zwu.shop.common.exception.BusinessException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Object>> handleBusinessException(BusinessException ex) {
        return ResponseEntity.ok(ApiResponse.fail(ex.getErrno(), ex.getMessage()));
    }
}
