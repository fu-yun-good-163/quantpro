package com.quantpro.web;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.quantpro.api.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 将校验失败、JSON 反序列化错误等转为 HTTP 200 + 业务码 {@code 9001}，与前端对「业务错误」的解析习惯一致。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Bean 校验失败（如 {@code @NotBlank}）转业务码 9001。 */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> validation(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().isEmpty()
                ? "参数错误"
                : ex.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
        return ResponseEntity.ok(ApiResponse.fail(9001, "参数错误: " + msg));
    }

    /** JSON 体缺失、类型不匹配等转业务码 9001。 */
    @ExceptionHandler({HttpMessageNotReadableException.class, InvalidFormatException.class})
    public ResponseEntity<ApiResponse<Void>> notReadable(Exception ex) {
        return ResponseEntity.ok(ApiResponse.fail(9001, "参数错误: " + ex.getMessage()));
    }

}
