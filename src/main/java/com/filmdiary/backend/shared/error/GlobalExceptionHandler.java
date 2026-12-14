package com.filmdiary.backend.shared.error;

import com.filmdiary.backend.catalog.exception.CatalogItemNotFoundException;
import com.filmdiary.backend.catalog.exception.CatalogProviderResponseException;
import com.filmdiary.backend.catalog.exception.CatalogProviderUnavailableException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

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

    @ExceptionHandler(CatalogProviderResponseException.class)
    public ProblemDetail handleCatalogProviderResponse(CatalogProviderResponseException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, exception.getMessage());
        problem.setTitle("Geçersiz katalog yanıtı");
        return problem;
    }
}
