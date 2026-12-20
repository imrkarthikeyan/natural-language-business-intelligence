package com.dashboard.exception;

import org.springframework.http.*;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.Instant;
import java.util.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log=LoggerFactory.getLogger(GlobalExceptionHandler.class);
    @ExceptionHandler(IllegalArgumentException.class) public ResponseEntity<Map<String,Object>> badRequest(IllegalArgumentException e){return error(HttpStatus.BAD_REQUEST,e.getMessage());}
    @ExceptionHandler(BadCredentialsException.class) public ResponseEntity<Map<String,Object>> unauthorized(BadCredentialsException e){return error(HttpStatus.UNAUTHORIZED,"Invalid email or password");}
    @ExceptionHandler(NoSuchElementException.class) public ResponseEntity<Map<String,Object>> notFound(NoSuchElementException e){return error(HttpStatus.NOT_FOUND,e.getMessage());}
    @ExceptionHandler(IllegalStateException.class) public ResponseEntity<Map<String,Object>> serviceUnavailable(IllegalStateException e){log.error("Dashboard service failure",e);return error(HttpStatus.BAD_GATEWAY,e.getMessage());}
    @ExceptionHandler(MethodArgumentNotValidException.class) public ResponseEntity<Map<String,Object>> validation(MethodArgumentNotValidException e){String message=e.getBindingResult().getFieldErrors().stream().findFirst().map(x->x.getField()+": "+x.getDefaultMessage()).orElse("Invalid request");return error(HttpStatus.BAD_REQUEST,message);}
    @ExceptionHandler(Exception.class) public ResponseEntity<Map<String,Object>> general(Exception e){log.error("Unhandled API exception",e);return error(HttpStatus.INTERNAL_SERVER_ERROR,"An unexpected server error occurred");}
    private ResponseEntity<Map<String,Object>> error(HttpStatus status,String message){Map<String,Object> body=new LinkedHashMap<>();body.put("timestamp",Instant.now().toString());body.put("status",status.value());body.put("error",status.getReasonPhrase());body.put("message",message);return ResponseEntity.status(status).body(body);}
}
