package com.flashsale.system.exception;

public class ResourceNotFoundException extends AppException {
    public ResourceNotFoundException(String resource, String field, Object value){
        super(String.format("%s not exit with %s = '%s'", resource, field, value), 404);
    }
}
