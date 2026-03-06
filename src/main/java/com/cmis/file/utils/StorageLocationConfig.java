package com.cmis.file.utils;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.io.File;

@Configuration
public class StorageLocationConfig {

    public static final String APP_NAME = "market-files";

    /**
     * The root directory to which all uploads for the application are uploaded.
     */
    public static File APP_STORAGE_DIRECTORY;

    /**
     * Things are first uploaded by the application server to this directory. it's a sort
     * of staging directory
     */
    public static File APP_STORAGE_UPLOADS_DIRECTORY;

    /**
     * When a file is uploaded, the resultant, completely uploaded file is
     * stored in this directory
     */
    public static File APP_STORAGE_FILES_DIRECTORY;

    @PostConstruct
    protected void setupStorage() throws Throwable {
        if (true) {
            APP_STORAGE_DIRECTORY = new File(System.getProperty("user.home"), APP_NAME);
            APP_STORAGE_UPLOADS_DIRECTORY = new File(APP_STORAGE_DIRECTORY, "uploads");
            APP_STORAGE_FILES_DIRECTORY = new File(APP_STORAGE_DIRECTORY, "files");
            File[] files = {APP_STORAGE_DIRECTORY, APP_STORAGE_UPLOADS_DIRECTORY, APP_STORAGE_FILES_DIRECTORY};
            for (File f : files) {
                if (!f.exists() && !f.mkdirs()) {
                    String msg = String.format("you must create the files directory ('%s') " +
                            "and make it accessible to this process. Unable to do so from this process.", f.getAbsolutePath());
                    throw new RuntimeException(msg);
                }
            }
        }
    }
}
