package com.project.backend.git.ExceptionHandle;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public Map<String,Object> handleNotFound(ResourceNotFoundException ex){
        return Map.of(
                "timestamp",LocalDateTime.now(),
                "error","Resource Not Found",
                "message",ex.getMessage()
        );
    }

}
