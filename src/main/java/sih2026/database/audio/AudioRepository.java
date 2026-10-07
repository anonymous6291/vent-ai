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

import org.springframework.data.jpa.repository.JpaRepository;
import sih2026.database.user.Department;

import java.util.List;
import java.util.Optional;

public interface AudioRepository extends JpaRepository<Audio, Long> {
    Optional<Audio> findByUsernameAndDepartmentAndMessageIdAndAudioId(
            String username,
            Department department,
            String messageId,
            String audioId
    );

    List<Audio> findAllByUsernameAndDepartment(
            String username,
            Department department
    );

    void deleteByUsernameAndDepartmentAndMessageIdAndAudioId(
            String username,
            Department department,
            String messageId,
            String audioId
    );
}
