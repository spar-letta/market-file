package com.cmis.file.utils.exceptions;


import com.cmis.file.utils.web.RestApiException;
import com.cmis.file.utils.web.RestApiHttpStatus;

public class BadRequestRestApiException extends RestApiException {
    private static final long serialVersionUID = 1L;

    public BadRequestRestApiException() {
        super(RestApiHttpStatus.BAD_REQUEST);
    }
}