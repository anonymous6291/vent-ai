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

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import sih2026.database.user.Department;

@Entity
@Table(name = "chat_audio")
@Getter
@Setter
public class Audio {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Department department;

    @Column(nullable = false)
    private String messageId;

    @Column(nullable = false)
    private String audioId;

    @Column(nullable = false)
    private String mimeType;

    Audio() {
    }

    public Audio(
            String username,
            Department department,
            String messageId,
            String audioId,
            String mimeType
    ) {
        this.username = username;
        this.department = department;
        this.messageId = messageId;
        this.audioId = audioId;
        this.mimeType = mimeType;
    }
}
