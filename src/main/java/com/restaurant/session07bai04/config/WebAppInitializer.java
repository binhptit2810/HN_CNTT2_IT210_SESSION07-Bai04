package com.restaurant.session07bai04.config;

import jakarta.servlet.MultipartConfigElement;
import jakarta.servlet.ServletRegistration;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class WebAppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {

    private static final String TEMP_UPLOAD_DIR = "C:/RikkeiFood_Temp/";
    private static final long MAX_FILE_SIZE = 2 * 1024 * 1024;
    private static final long MAX_REQUEST_SIZE = 2 * 1024 * 1024;
    private static final int FILE_SIZE_THRESHOLD = 0;

    @Override
    protected Class<?>[] getRootConfigClasses() {
        return null;
    }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class[]{com.restaurant.session07bai04.config.AppConfiguration.class};
    }

    @Override
    protected String[] getServletMappings() {
        return new String[]{"/"};
    }

    @Override
    protected void customizeRegistration(ServletRegistration.Dynamic registration) {
        Path uploadTempPath = Path.of(TEMP_UPLOAD_DIR);
        try {
            Files.createDirectories(uploadTempPath);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create upload temp directory: " + uploadTempPath, e);
        }

        MultipartConfigElement multipartConfig = new MultipartConfigElement(
                uploadTempPath.toAbsolutePath().toString(),
                MAX_FILE_SIZE,
                MAX_REQUEST_SIZE,
                FILE_SIZE_THRESHOLD
        );
        registration.setMultipartConfig(multipartConfig);
    }
}

