package com.onehippo.cms7.eforms.demo.behaviors;

public class RestServiceException extends RuntimeException {
    public RestServiceException(String s, Exception e) {
        super(s, e);
    }
}
