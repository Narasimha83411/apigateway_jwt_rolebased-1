package com.auth_service.Authservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handelGlobleException(Exception ex, WebRequest webRequest){
        ErorrMessages erorrMessages = new ErorrMessages(LocalDateTime.now(), ex.getMessage(), webRequest.getDescription(false), "INTERNAL_SERVER_ERROR");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(erorrMessages);
    }
    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ErorrMessages> userAlreadyExistsExcdeption(UserAlreadyExistsException ex, WebRequest webRequest){
        ErorrMessages erorrMessages = new ErorrMessages(LocalDateTime.now(), ex.getMessage(), webRequest.getDescription(false), "USER_ALREADY_EXSITS");
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erorrMessages);
    }
    @ExceptionHandler(InvalidRegistrationException.class)
    public ResponseEntity<?> invalidRegistrationException(InvalidRegistrationException ex){

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> userAlreadyExistsExcdeption(MethodArgumentNotValidException ex){
        HashMap<String,String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage()));
        System.out.println();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }


}
