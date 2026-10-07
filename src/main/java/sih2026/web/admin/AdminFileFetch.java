package sih2026.web.admin;

/*
 * Copyright (c) 2026 Anish Kumar Shaw
 *
 * Licensed under the MIT License.
 * See the LICENSE file in the project root for license terms.
 *
 * Original project:
 * https://github.com/anonymous6291/sih2026
 */

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import sih2026.database.audio.AudioStorageManager;
import sih2026.database.document.DocumentStorageManager;
import sih2026.database.user.Department;

import java.nio.file.Path;

@Controller
@RequestMapping("/admin/download")
public class AdminFileFetch {
    private final DocumentStorageManager documentStorageManager;
    private final AudioStorageManager audioStorageManager;

    public AdminFileFetch(DocumentStorageManager documentStorageManager, AudioStorageManager audioStorageManager) {
        this.documentStorageManager = documentStorageManager;
        this.audioStorageManager = audioStorageManager;
    }

    @GetMapping("/file/{documentId}")
    public ResponseEntity<Resource> downloadFile(@PathVariable("documentId") String documentId) {

        if (documentId.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        DocumentStorageManager.DocumentNameAndPath documentNameAndPath =
                documentStorageManager.getDocumentNameAndPathByDocumentId(documentId);

        if (documentNameAndPath == null) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(documentNameAndPath.documentPath());

        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + documentNameAndPath.documentName() + "\""
                )
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    @GetMapping("/audio/{department}/{username}/{messageId}/{audioId}")
    public ResponseEntity<Resource> fetchAudio(
            @PathVariable("username") String username,
            @PathVariable("department") Department department,
            @PathVariable("messageId") String messageId,
            @PathVariable("audioId") String audioId
    ) {

        AudioStorageManager.AudioPathAndMimeType pathAndMimeType
                = audioStorageManager
                .getAudioPathAndMimeType(
                        username,
                        department,
                        messageId,
                        audioId
                );

        if (pathAndMimeType == null) {
            return ResponseEntity.notFound().build();
        }

        Path filePath = pathAndMimeType.audioPath();

        Resource resource = new FileSystemResource(filePath);

        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }
}
