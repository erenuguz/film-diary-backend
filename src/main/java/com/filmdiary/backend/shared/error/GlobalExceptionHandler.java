package com.filmdiary.backend.shared.error;

import com.filmdiary.backend.catalog.exception.CatalogItemNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.filmdiary.backend.catalog.exception.CatalogProviderUnavailableException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CatalogItemNotFoundException.class)
    public ProblemDetail handleCatalogItemNotFound(
            CatalogItemNotFoundException exception
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );

        problem.setTitle("İçerik bulunamadı");

        return problem;
    }

    @ExceptionHandler(CatalogProviderUnavailableException.class)
    public ProblemDetail handleCatalogProviderUnavailable(
            CatalogProviderUnavailableException exception
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.SERVICE_UNAVAILABLE,
                exception.getMessage()
        );

        problem.setTitle("Katalog hizmetine ulaşılamıyor");

        return problem;
    }
}