package com.cmis.file.service;

import com.cmis.file.exceptions.BadRequestRestApiException;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.io.InputStream;

public interface LocalStorageService {
    void writeFile(MultipartFile file, String filename) throws BadRequestRestApiException;

    InputStream readFile(String filename) throws FileNotFoundException;
}
