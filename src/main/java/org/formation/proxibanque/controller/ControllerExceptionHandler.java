package org.formation.proxibanque.controller;

import org.formation.proxibanque.exception.ClientNonFortuneException;
import org.formation.proxibanque.exception.IntrouvableException;
import org.formation.proxibanque.exception.LimiteClientsException;
import org.formation.proxibanque.exception.SoldeInsuffisantException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ControllerExceptionHandler {

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    Map<String, String> handleValidationExceptions(MethodArgumentNotValidException e) {
        return e.getBindingResult().getFieldErrors().stream()
                .collect(
                        Collectors.toMap(
                                FieldError::getField,
                                FieldError::getDefaultMessage,
                                (premier, second) -> premier
                        )
                );
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(IntrouvableException.class)
    Map<String, String> handleIntrouvable(IntrouvableException e) {
        return Map.of("erreur", e.getMessage());
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler({
            LimiteClientsException.class,
            SoldeInsuffisantException.class,
            ClientNonFortuneException.class,
            IllegalArgumentException.class
    })
    Map<String, String> handleErreurMetier(RuntimeException e) {
        return Map.of("erreur", e.getMessage());
    }
}
