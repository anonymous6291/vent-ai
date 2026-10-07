package sih2026.database.audio;

/*
 * Copyright (c) 2026 Anish Kumar Shaw
 *
 * Licensed under the MIT License.
 * See the LICENSE file in the project root for license terms.
 *
 * Original project:
 * https://github.com/anonymous6291/sih2026
 */

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import sih2026.database.user.Department;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class AudioStorageManager {
    private static final String AUDIO_STORAGE_PATH = "audio/";
    private final AudioService audioService;

    public AudioStorageManager(AudioService audioService) {
        this.audioService = audioService;
    }

    private String sanitizeFileName(String name) {
        return Path.of(name).normalize().getFileName().toString();
    }

    private Path getStoragePath(
            String username,
            Department department,
            String audioId
    ) {
        return Path.of(
                AUDIO_STORAGE_PATH,
                sanitizeFileName(department.toString()),
                sanitizeFileName(username),
                sanitizeFileName(audioId)
        );
    }

    public String storeAudio(
            String username,
            Department department,
            String messageId,
            MultipartFile audioFile,
            String mimeType
    ) throws Exception {

        String audioId = UUID.randomUUID().toString();

        Path audioPath = getStoragePath(username, department, audioId);

        Files.createDirectories(audioPath.getParent());

        audioFile.transferTo(audioPath);

        audioService
                .addAudio(
                        username,
                        department,
                        messageId,
                        audioId,
                        mimeType
                );

        return audioId;
    }

    public AudioPathAndMimeType getAudioPathAndMimeType(
            String username,
            Department department,
            String messageId,
            String audioId
    ) {

        Path audioPath =
                getStoragePath(username, department, audioId);

        if (!Files.exists(audioPath)) {
            return null;
        }

        Audio audio =
                audioService
                        .getAudio(username, department, messageId, audioId);

        if (audio == null) {
            return null;
        }

        return new AudioPathAndMimeType(
                audioPath,
                audio.getMimeType()
        );
    }

    public void deleteAudio(
            String username,
            Department department,
            String messageId,
            String audioId
    ) throws Exception {

        Path audioPath =
                getStoragePath(username, department, audioId);

        Files.delete(audioPath);

        audioService
                .deleteAudio(
                        username,
                        department,
                        messageId,
                        audioId
                );
    }

    public record AudioPathAndMimeType(Path audioPath, String mimeType) {
    }
}
