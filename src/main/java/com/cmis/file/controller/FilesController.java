package com.cmis.file.controller;

import com.cmis.file.docs.Examples;
import com.cmis.file.exceptions.BadRequestRestApiException;
import com.cmis.file.model.FileMetadata;
import com.cmis.file.service.StorageService;
import com.cmis.file.views.BaseView;
import com.fasterxml.jackson.annotation.JsonView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.converters.models.PageableAsQueryParam;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;


@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/files")
@Tag(name = "files")
public class FilesController {

    private final StorageService storageService;


    @PreAuthorize("hasAuthority('UPLOAD_FILE')")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @JsonView({BaseView.FilesView.class})
    @Operation(summary = "Upload File", description = "Upload File",
            responses = {
                    @ApiResponse(responseCode = "200", description = "OK", content = @Content(mediaType = "application/json", schema = @Schema(example = Examples.UPLOAD_FILE_OK_Response))),
                    @ApiResponse(responseCode = "404", description = "Input Error", content = @Content(mediaType = "application/json", schema = @Schema(example = Examples.UPLOAD_FILE_Error_Response)))})
    public FileMetadata uploadFile(@RequestParam("file") MultipartFile file,
                                   @RequestParam(name = "referenceId") String referenceId,
                                   @RequestParam(name = "fileDescription", required = false) String fileDescription,
                                   @Parameter(hidden = true) Authentication loggedInUserDetails) throws IOException, BadRequestRestApiException {

        return storageService.storeFile(loggedInUserDetails, file, referenceId, fileDescription);
    }

    @PreAuthorize("hasAuthority('READ_FILES')")
    @GetMapping
    @JsonView({BaseView.FilesView.class})
    @Operation(summary = "Get Files", description = "Get Files",
            responses = {@ApiResponse(responseCode = "200", description = "OK", content = @Content(mediaType =
                    "application/json", schema = @Schema(example = Examples.GET_FILES_OK_Response))),})
    @PageableAsQueryParam
    public Page<FileMetadata> getFileMetadata(@RequestParam(required = false, name = "referenceId") String referenceId,
                                              @RequestParam(required = false, name = "searchParam") String searchParam,
                                              @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable,
                                              @Parameter(hidden = true) Authentication loggedInUserDetails) {

        return storageService.getFiles(loggedInUserDetails, referenceId, searchParam, pageable);
    }

    @PreAuthorize("hasAuthority('VIEW_FILE')")
    @GetMapping("/viewFile/{filename}")
    public ResponseEntity<Resource> getFile(@PathVariable String filename,
                                            @Parameter(hidden = true) Authentication loggedInUserDetails) {
        return storageService.readSingleFile(filename, loggedInUserDetails);
    }


    @PreAuthorize("hasAuthority('READ_FILES')")
    @GetMapping("/myFile/{referenceId}")
    @JsonView({BaseView.FilesView.class})
    @Operation(summary = "Get my Files", description = "Get my Files",
            responses = {@ApiResponse(responseCode = "200", description = "OK", content = @Content(mediaType =
                    "application/json", schema = @Schema(example = Examples.GET_FILES_OK_Response))),})
    @PageableAsQueryParam
    public Page<FileMetadata> getMyFiles(@PathVariable(name = "referenceId") String referenceId,
                                         @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable,
                                         @Parameter(hidden = true) Authentication loggedInUserDetails) {

        return storageService.getMyFiles(loggedInUserDetails, referenceId, pageable);
    }

    @DeleteMapping("/{publicId}")
    @PreAuthorize("hasAuthority('DELETE_FILE')")
    @JsonView(BaseView.FilesView.class)
    @Operation(summary = "delete file details", responses = {
            @ApiResponse(responseCode = "200", description = "OK", content = @Content(mediaType = "application/json", schema = @Schema(example = "")))})
    public void deleteFile(@PathVariable UUID publicId,
                              @Parameter(hidden = true) Authentication loggedInUser) {
        storageService.deleteFile(publicId, loggedInUser);
    }
}
