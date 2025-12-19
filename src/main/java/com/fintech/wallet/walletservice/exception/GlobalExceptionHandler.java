package com.fintech.wallet.walletservice.exception;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fintech.wallet.walletservice.dto.response.ResponseResult;
import com.fintech.wallet.walletservice.model.enums.ResponseCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;

import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public ResponseEntity<ResponseResult> onConstraintValidationException(ConstraintViolationException e) {
        ResponseResult responseResult = new ResponseResult(ResponseCode._99.getCode(), e.getMessage(), null);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseResult);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ResponseResult> badRequestException(Exception e, HttpServletRequest request) {
        log.info("BadRequestException: {}", e.getMessage());
        ResponseResult responseResult = new ResponseResult(ResponseCode._99.getCode(), e.getMessage(), null);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseResult);
    }

    @ExceptionHandler(InsufficientBalanceException.class)
    public ResponseEntity<ResponseResult> insufficientBalanceException(InsufficientBalanceException e, HttpServletRequest request) {
        log.info("InsufficientBalanceException: {}", e.getMessage());
        ResponseResult responseResult = new ResponseResult(ResponseCode._99.getCode(), e.getMessage(), null);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseResult);
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ResponseResult> handleMissingRequestHeaderException(MissingRequestHeaderException e) {
        log.info("MissingRequestHeaderException: {}", e.getMessage());
        ResponseResult responseResult = new ResponseResult(ResponseCode._99.getCode(), e.getMessage(), null);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseResult);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ResponseResult> notFoundException(Exception e, HttpServletRequest request) {
        log.info(e.getMessage());
        ResponseResult responseResult = new ResponseResult("404", e.getMessage(), null);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseResult);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public ResponseEntity<ResponseResult> onMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        String errors = e.getFieldErrors()
                .stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .collect(Collectors.joining("; "));

        ResponseResult responseResult = new ResponseResult("99", errors, null);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseResult);
    }

    @ExceptionHandler({ForbiddenException.class, HttpClientErrorException.Forbidden.class})
    public ResponseEntity<ResponseResult> forbidden(Exception e, HttpServletRequest request) {
        log.info(e.getMessage());
        ResponseResult responseResult = new ResponseResult("99", e.getMessage(), null);
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(responseResult);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseResult> handleException(Exception e, HttpServletRequest request) {
        log.error("Exception: ", e);
        ResponseResult responseResult = new ResponseResult(ResponseCode._55.getCode(), e.getMessage(), null);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(responseResult);
    }

    @ExceptionHandler(JsonMappingException.class)
    public ResponseEntity<ResponseResult> handleJsonMappingException(Exception e, HttpServletRequest request) {
        log.info("JsonMappingException: {}", e.getMessage());
        ResponseResult responseResult = new ResponseResult(ResponseCode._55.getCode(), "Json Mapping Exception occurred", null);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(responseResult);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ResponseResult> handleRuntimeException(Exception e, HttpServletRequest request) {
        log.error("RuntimeException: ", e);
        ResponseResult responseResult = new ResponseResult(ResponseCode._55.getCode(), e.getMessage(), null);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(responseResult);
    }
}
