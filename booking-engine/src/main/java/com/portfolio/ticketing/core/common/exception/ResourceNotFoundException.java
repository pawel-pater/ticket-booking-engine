package com.portfolio.ticketing.core.common.exception;

import java.util.UUID;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String resourceName, UUID id) {
        super(String.format("%s with id: %s not found", resourceName, id.toString()));
    }
}
