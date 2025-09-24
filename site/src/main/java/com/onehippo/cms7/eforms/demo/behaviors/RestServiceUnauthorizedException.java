package com.onehippo.cms7.eforms.demo.behaviors;



import javax.ws.rs.WebApplicationException;

public class RestServiceUnauthorizedException extends RuntimeException {
    public RestServiceUnauthorizedException(String s, WebApplicationException e) {
        super(s, e);
    }
    
}
