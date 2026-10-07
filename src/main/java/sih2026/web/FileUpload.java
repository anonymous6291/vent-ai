package sih2026.web;

/*
 * Copyright (c) 2026 Anish Kumar Shaw
 *
 * Licensed under the MIT License.
 * See the LICENSE file in the project root for license terms.
 *
 * Original project:
 * https://github.com/anonymous6291/sih2026
 */

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import sih2026.database.audio.AudioStorageManager;
import sih2026.database.document.DocumentStorageManager;
import sih2026.database.user.Department;

import java.util.LinkedList;
import java.util.List;

@RestController
@RequestMapping("/upload")
public class FileUpload {
    private final DocumentStorageManager documentStorageManager;
    private final AudioStorageManager audioStorageManager;

    public FileUpload(DocumentStorageManager documentStorageManager, AudioStorageManager audioStorageManager) {
        this.documentStorageManager = documentStorageManager;
        this.audioStorageManager = audioStorageManager;
    }

    @PostMapping("/file")
    public Result uploadFile(@RequestParam(value = "files") MultipartFile[] files, Authentication authentication) {
        String username = authentication.getName();

        String role = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .map(r -> r != null && r.startsWith("ROLE_") ? r.substring(5) : r)
                .findFirst()
                .orElse(null);

        Department department = Department.valueOf(role);

        List<DocumentStorageManager.DocumentNameAndId> documents = new LinkedList<>();

        for (MultipartFile multipartFile : files) {
            DocumentStorageManager.DocumentNameAndId documentNameAndId = documentStorageManager.storeDocument(username, department, multipartFile);
            if (documentNameAndId != null) {
                documents.add(documentNameAndId);
            }
        }

        return new Result(documents);
    }

    @PostMapping("/audio")
    public ResponseEntity<String> uploadAudio(
            @RequestPart(value = "messageId") String messageId,
            @RequestPart(value = "file") MultipartFile file,
            @RequestPart(value = "mimeType") String mimeType,
            Authentication authentication
    ) {
        try {

            if (mimeType == null || mimeType.isBlank()) {
                return ResponseEntity.badRequest().build();
            }

            String username = authentication.getName();

            String role = authentication.getAuthorities()
                    .stream()
                    .map(GrantedAuthority::getAuthority)
                    .map(r -> r != null && r.startsWith("ROLE_") ? r.substring(5) : r)
                    .findFirst()
                    .orElse(null);

            Department department = Department.valueOf(role);

            String audioId = audioStorageManager.storeAudio(
                    username,
                    department,
                    messageId,
                    file,
                    mimeType
            );

            if (audioId == null) {
                return ResponseEntity.badRequest().build();
            }

            return ResponseEntity.ok(audioId);
        } catch (Exception e) {
            IO.println(e);
            return ResponseEntity.internalServerError().build();
        }
    }

    public record Result(List<DocumentStorageManager.DocumentNameAndId> documents) {
    }
}
