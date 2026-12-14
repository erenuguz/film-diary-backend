package com.filmdiary.backend.catalog.exception;

public class CatalogProviderResponseException extends RuntimeException {
    public CatalogProviderResponseException(String message, Throwable cause) {
        super(message, cause);
    }
}
