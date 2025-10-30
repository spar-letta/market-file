package com.cmis.file.utils;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import java.io.File;

@Component
public class FileMetadataToFileConverter implements Converter<String, File> {

    @Override
    public File convert(String source) {
        return new File(StorageLocationConfig.APP_STORAGE_FILES_DIRECTORY, source);
    }
}