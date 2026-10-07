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

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import sih2026.database.user.Department;

import java.util.List;

@Service
public class AudioService {
    private final AudioRepository audioRepository;

    public AudioService(AudioRepository audioRepository) {
        this.audioRepository = audioRepository;
    }

    public void addAudio(
            String username,
            Department department,
            String messageId,
            String audioId,
            String mimeType
    ) {
        Audio audio =
                new Audio(username, department, messageId, audioId, mimeType);

        audioRepository.save(audio);
    }

    public Audio getAudio(
            String username,
            Department department,
            String messageId,
            String audioId
    ) {
        return audioRepository.findByUsernameAndDepartmentAndMessageIdAndAudioId(
                        username,
                        department,
                        messageId,
                        audioId
                )
                .orElse(null);
    }

    public List<Audio> getAllAudios(
            String username,
            Department department
    ) {
        return audioRepository.findAllByUsernameAndDepartment(
                username,
                department
        );
    }


    @Transactional
    public void deleteAudio(
            String username,
            Department department,
            String messageId,
            String audioId
    ) {
        audioRepository
                .deleteByUsernameAndDepartmentAndMessageIdAndAudioId(
                        username,
                        department,
                        messageId,
                        audioId
                );
    }
}
