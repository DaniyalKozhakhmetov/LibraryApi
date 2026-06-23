package com.example.LibraryApi.service;

import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.FileList;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoogleDriveService {

    private final Drive drive;

    @Value("${google.drive.root-folder-id:#{null}}")
    private String rootFolderId;

    @Value("${google.drive.book-covers-folder-id:#{null}}")
    private String bookCoversFolderId;

    @Value("${google.drive.book-files-folder-id:#{null}}")
    private String bookFilesFolderId;

    public String uploadFile(MultipartFile multipartFile, String folderType) throws IOException {
        String fileName = generateSafeFileName(multipartFile.getOriginalFilename());
        String folderId = resolveFolderId(folderType);

        log.info("Uploading file '{}' to Google Drive folder: {}", fileName, folderType);

        File fileMetadata = new File();
        fileMetadata.setName(fileName);
        fileMetadata.setParents(Collections.singletonList(folderId));

        InputStream inputStream = new ByteArrayInputStream(multipartFile.getBytes());
        com.google.api.client.http.InputStreamContent mediaContent =
                new com.google.api.client.http.InputStreamContent(
                        multipartFile.getContentType(), inputStream);

        File uploadedFile = drive.files()
                .create(fileMetadata, mediaContent)
                .setFields("id, name, webViewLink, webContentLink")
                .execute();

        makeFilePublic(uploadedFile.getId());

        log.info("File uploaded successfully: {} (ID: {})",
                uploadedFile.getName(), uploadedFile.getId());

        return uploadedFile.getWebContentLink();
    }

    public void deleteFile(String fileId) throws IOException {
        log.info("Deleting file from Google Drive: {}", fileId);
        drive.files().delete(fileId).execute();
    }

    public Optional<String> findFileIdByName(String fileName) throws IOException {
        String query = String.format("name = '%s' and trashed = false", fileName);
        FileList result = drive.files().list()
                .setQ(query)
                .setFields("files(id, name)")
                .execute();

        return result.getFiles().stream()
                .findFirst()
                .map(File::getId);
    }

    /**
     * Tests connectivity to Google Drive by listing up to 1 file.
     * Used by the /api/drive/test endpoint.
     */
    public boolean testConnection() {
        try {
            drive.files().list()
                    .setPageSize(1)
                    .setFields("files(id)")
                    .execute();
            log.info("Google Drive connection test: OK");
            return true;
        } catch (IOException e) {
            log.error("Google Drive connection test failed: {}", e.getMessage());
            return false;
        }
    }

    private String resolveFolderId(String folderType) throws IOException {
        return switch (folderType) {
            case "book-covers" -> bookCoversFolderId != null
                    ? bookCoversFolderId
                    : createFolder("Book Covers", rootFolderId);
            case "book-files" -> bookFilesFolderId != null
                    ? bookFilesFolderId
                    : createFolder("Book Files", rootFolderId);
            default -> rootFolderId != null
                    ? rootFolderId
                    : createFolder("Library Files", null);
        };
    }

    private String createFolder(String folderName, String parentFolderId) throws IOException {
        File folderMetadata = new File();
        folderMetadata.setName(folderName);
        folderMetadata.setMimeType("application/vnd.google-apps.folder");

        if (parentFolderId != null) {
            folderMetadata.setParents(Collections.singletonList(parentFolderId));
        }

        File folder = drive.files().create(folderMetadata)
                .setFields("id")
                .execute();

        log.info("Created folder '{}' with ID: {}", folderName, folder.getId());
        return folder.getId();
    }

    private void makeFilePublic(String fileId) throws IOException {
        com.google.api.services.drive.model.Permission permission =
                new com.google.api.services.drive.model.Permission();
        permission.setType("anyone");
        permission.setRole("reader");

        drive.permissions().create(fileId, permission).execute();
        log.debug("Made file {} publicly accessible", fileId);
    }

    private String generateSafeFileName(String originalFileName) {
        String safeName = originalFileName != null
                ? originalFileName.replaceAll("[^a-zA-Z0-9.-]", "_")
                : "unnamed_file";

        return String.format("%s_%s",
                UUID.randomUUID().toString().substring(0, 8),
                safeName);
    }
}
