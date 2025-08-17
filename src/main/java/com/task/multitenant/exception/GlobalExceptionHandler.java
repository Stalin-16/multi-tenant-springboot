package com.task.multitenant.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.task.multitenant.dto.response.CommonResponse;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<CommonResponse> handleIllegalArgumentException(IllegalArgumentException ex) {
        CommonResponse res = new CommonResponse();
        res.setStatus(HttpStatus.BAD_REQUEST.value()); // 400
        res.setMessage(ex.getMessage());
        res.setData(null);
        return new ResponseEntity<>(res, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<CommonResponse> handleIllegalStateException(IllegalStateException ex) {
        CommonResponse res = new CommonResponse();
        res.setStatus(HttpStatus.BAD_REQUEST.value());
        res.setMessage(ex.getMessage());
        res.setData(null);
        return new ResponseEntity<>(res, HttpStatus.BAD_REQUEST);
    }
}
