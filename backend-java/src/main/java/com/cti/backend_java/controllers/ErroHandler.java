package com.cti.backend_java.controllers;

import java.util.Map;

import com.cti.backend_java.config.ApiException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice 
public class ErroHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Map<String, String>> tratarErroApi(ApiException e) {
        return ResponseEntity.status(e.getStatus()).body(Map.of("message", e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> tratarErroDto(MethodArgumentNotValidException e) {
        var erro = e.getBindingResult().getFieldErrors().get(0);
        return ResponseEntity.badRequest().body(Map.of(
            "mensagem", "Dados inválidos",
            "campo", erro.getField(),
            "erro", erro.getDefaultMessage()
        ));
    }
}
