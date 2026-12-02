package com.filmdiary.backend.catalog.exception;

public class CatalogProviderUnavailableException extends RuntimeException {

    public CatalogProviderUnavailableException(
            String message,
            Throwable cause
    ) {
        super(message, cause);
    }
}