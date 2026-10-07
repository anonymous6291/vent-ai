package sih2026.agent.tools.speechtotext;

/*
 * Copyright (c) 2026 Anish Kumar Shaw
 *
 * Licensed under the MIT License.
 * See the LICENSE file in the project root for license terms.
 *
 * Original project:
 * https://github.com/anonymous6291/sih2026
 */

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

@Service
public class WhisperHandler {
    @Value("${speech_to_text.url}")
    private String WHISPER_URL;
    private final RestClient whisperClient;
    private final Base64.Decoder base64Decoder = Base64.getDecoder();

    WhisperHandler() {
        whisperClient = RestClient.create(WHISPER_URL);
    }

    public String convertAudioToText(Path filePath) throws Exception {
        return convertAudioToText0(
                Files.readAllBytes(filePath),
                null
        );
    }

    public String convertAudioToText(String base64_audio, String mimeType) throws Exception {
        return convertAudioToText0(
                base64Decoder.decode(base64_audio),
                mimeType
        );
    }

    private String convertAudioToText0(byte[] data, String mimeType) throws Exception {
        MultiValueMap<String, Object> multiValueMap
                = new LinkedMultiValueMap<>();

        multiValueMap.add(
                "response_format",
                "text"
        );

        multiValueMap.add(
                "file",
                new ByteArrayResource(
                        data
                ) {
                    @Override
                    public String getFilename() {
                        return "audio";
                    }
                }
        );

        IO.println(WHISPER_URL);

        return whisperClient
                .post()
                .uri(URI.create(WHISPER_URL))
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(multiValueMap)
                .retrieve()
                .body(String.class);
    }
}
