package com.cmis.file.service;

import com.cmis.file.exceptions.BadRequestRestApiException;
import com.cmis.file.utils.FileMetadataToFileConverter;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.http.fileupload.IOUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;

@Slf4j
@Service
public class LocalStorageServiceImpl implements LocalStorageService {

    private final FileMetadataToFileConverter fileMetadataToFileConverter;

    public LocalStorageServiceImpl(FileMetadataToFileConverter fileMetadataToFileConverter) {
        this.fileMetadataToFileConverter = fileMetadataToFileConverter;
    }

    @Async
    @Override
    public void writeFile(@NonNull MultipartFile multipartFile, String newFilename) throws BadRequestRestApiException {
        ByteArrayInputStream byteArrayInputStream = null;
        FileOutputStream fileOutputStream = null;
        try {
            byte[] bytesForFile = FileCopyUtils.copyToByteArray(multipartFile.getInputStream());
            File file = fileMetadataToFileConverter.convert(newFilename);
            if (file != null && file.exists()) {
                file.delete();
            }
            fileOutputStream = new FileOutputStream(file);
            byteArrayInputStream = new ByteArrayInputStream(bytesForFile);
            IOUtils.copy(byteArrayInputStream, fileOutputStream);
        } catch (IOException e) {
            throw new BadRequestRestApiException("Sorry. File could not be uploaded");
        } finally {
            IOUtils.closeQuietly(fileOutputStream);
            IOUtils.closeQuietly(byteArrayInputStream);
        }
    }

    @Override
    public InputStream readFile(String filename) throws FileNotFoundException {
        return new FileInputStream(fileMetadataToFileConverter.convert(filename));
    }

}
