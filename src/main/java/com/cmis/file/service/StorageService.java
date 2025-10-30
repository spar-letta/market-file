package com.cmis.file.service;

import com.cmis.file.exceptions.BadRequestRestApiException;
import com.cmis.file.model.FileMetadata;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

public interface StorageService {
    FileMetadata storeFile(Authentication loggedInUserDetails, MultipartFile file,
                           String referenceId, String fileDescription) throws BadRequestRestApiException, IOException;

    Page<FileMetadata> getFiles(Authentication loggedInUserDetails, String referenceId,
                                String searchParam, Pageable pageable);

    ResponseEntity<Resource> readSingleFile(String filename, Authentication loggedInUserDetails);

    Page<FileMetadata> getMyFiles(Authentication loggedInUserDetails, String referenceId, Pageable pageable);

    void deleteFile(UUID publicId, Authentication loggedInUser);
}
