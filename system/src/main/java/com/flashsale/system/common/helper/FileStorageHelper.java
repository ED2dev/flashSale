package com.flashsale.system.common.helper;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.*;
import java.util.UUID;

public final class FileStorageHelper {
    private static final String EXPORT_DIR = "storage/exports/";
    private static final String TEMP_DIR = "storage/temp/";

    private FileStorageHelper() {}

    // Lưu file export
    public static String saveExportFile(ByteArrayInputStream stream, String fileName) {
        try {
            Path dir = Paths.get(EXPORT_DIR);
            Files.createDirectories(dir);
            Path filePath = dir.resolve(fileName);
            Files.copy(stream, filePath, StandardCopyOption.REPLACE_EXISTING);
            return filePath.toString();
        } catch (IOException e) {
            throw new RuntimeException("Failed to save export file", e);
        }
    }

    // Lưu file import tạm
    public static String saveTempFile(MultipartFile file) {
        try {
            Path dir = Paths.get(TEMP_DIR);
            Files.createDirectories(dir);
            String tempName = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Path tempPath = dir.resolve(tempName);
            file.transferTo(tempPath);
            return tempPath.toString();
        } catch (IOException e) {
            throw new RuntimeException("Failed to save temp file", e);
        }
    }

    // Đọc file export để download
    public static ByteArrayInputStream readFile(String filePath) {
        try {
            byte[] bytes = Files.readAllBytes(Paths.get(filePath));
            return new ByteArrayInputStream(bytes);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read file: " + filePath, e);
        }
    }

    // Xóa file tạm sau khi import xong
    public static void deleteTempFile(String filePath) {
        try {
            Files.deleteIfExists(Paths.get(filePath));
        } catch (IOException e) {
            // log nhưng không throw
        }
    }
}
