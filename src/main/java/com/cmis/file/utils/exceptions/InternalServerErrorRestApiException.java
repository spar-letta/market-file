package com.cmis.file.utils.exceptions;

import com.cmis.file.utils.web.RestApiException;
import com.cmis.file.utils.web.RestApiHttpStatus;

public class InternalServerErrorRestApiException extends RestApiException {
    private static final long serialVersionUID = 1L;

    public InternalServerErrorRestApiException() {
        super(RestApiHttpStatus.INTERNAL_SERVER_ERROR);
    }
}