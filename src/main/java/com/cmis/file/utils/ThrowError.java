package com.cmis.file.utils;

import com.cmis.file.utils.exceptions.BadRequestRestApiException;
import org.springframework.stereotype.Component;

@Component
public class ThrowError {
    public void throwException(String errorMessage){
        throw new BadRequestRestApiException()
                .developerMessage(errorMessage)
                .userMessage("Sorry, %s", errorMessage);
    }
}