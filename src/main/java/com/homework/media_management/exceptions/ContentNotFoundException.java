package com.homework.media_management.exceptions;

public class ContentNotFoundException extends RuntimeException {

    public ContentNotFoundException(String resource, long id) {
        super("%s %d was not found".formatted(resource, id));
    }

}
