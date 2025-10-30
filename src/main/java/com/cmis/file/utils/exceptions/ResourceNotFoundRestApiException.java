package com.cmis.file.utils.exceptions;

import com.cmis.file.utils.web.RestApiException;
import com.cmis.file.utils.web.RestApiHttpStatus;

public class ResourceNotFoundRestApiException extends RestApiException {
    private static final long serialVersionUID = 1L;

    public ResourceNotFoundRestApiException() {
        super(RestApiHttpStatus.NOT_FOUND);
    }
}