package com.writerbubble.draftcircle.exceptions;

import lombok.Getter;

/**
 * Thrown when the requested resource (ie. user) is not found through a repository method.
 */
@Getter
public class ResourceNotFoundException extends RuntimeException {
    private final String resourceName;
    private final Long resourceId;
    private final String resourceCriteria;


    public ResourceNotFoundException(String message) {
        super(message);
        this.resourceName = null;
        this.resourceId = null;
        this.resourceCriteria = null;
    }

    public ResourceNotFoundException(String resourceName, Long resourceId) {
        super(String.format("%s with ID '%s' not found", resourceName, resourceId));
        this.resourceName = resourceName;
        this.resourceId = resourceId;
        this.resourceCriteria = null;
    }

    public ResourceNotFoundException(String resourceName, String resourceCriteria) {
        super(String.format("%s with criteria '%s' not found", resourceName, resourceCriteria));
        this.resourceName = resourceName;
        this.resourceId = null;
        this.resourceCriteria = resourceCriteria;
    }

    public ResourceNotFoundException(String resourceName, Long resourceId, String customMessage) {
        super(customMessage);
        this.resourceName = resourceName;
        this.resourceId = resourceId;
    }

}
