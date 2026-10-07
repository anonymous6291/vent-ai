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

import org.springframework.stereotype.Service;
import sih2026.agent.tools.Tool;
import sih2026.agent.tools.ToolManager;
import sih2026.database.document.DocumentStorageManager;
import sih2026.database.user.Department;

import java.nio.file.Path;
import java.util.List;

@Service
public class SpeechToTextTool implements Tool {
    private static final String TOOL_NAME = "speech_to_text";
    private static final String TOOL_DESCRIPTION = """
            Use it to extract text from audio_id files.""";
    private static final String TOOL_USAGE_DESCRIPTION = """
            Tool "{name}":
            
            It can extract text from audio_id files. It supports multilingual audio_id files. Use it to extract text from audio_id files.
            
            Example:
            
            {name}:
            [documentId1, documentId2, .....]
            Extract texts from the attached audio_id files.
            
            """.replaceAll("\\{name}", TOOL_NAME);
    private static final String RUNNING_DESCRIPTION = "Extracting texts from audio_id files....";

    private final WhisperHandler whisperHandler;
    private final DocumentStorageManager documentStorageManager;

    SpeechToTextTool(ToolManager toolManager, WhisperHandler whisperHandler, DocumentStorageManager documentStorageManager) {
        this.whisperHandler = whisperHandler;
        this.documentStorageManager = documentStorageManager;
        toolManager.registerTool(TOOL_NAME, this);
    }

    @Override
    public String getToolName() {
        return TOOL_NAME;
    }

    @Override
    public String getDescription() {
        return TOOL_DESCRIPTION;
    }

    @Override
    public String getUsageDescription() {
        return TOOL_USAGE_DESCRIPTION;
    }

    @Override
    public String getRunningDescription() {
        return RUNNING_DESCRIPTION;
    }

    @Override
    public ToolResponse performTask(String username, Department department, String request) throws Exception {
        try {
            RequestAndDocumentId requestAndDocumentId = parseRequest(request);

            StringBuilder result = new StringBuilder();

            for (String documentId : requestAndDocumentId.documentIds()) {

                DocumentStorageManager.DocumentNameAndPath nameAndPath
                        = documentStorageManager.getDocumentNameAndPath(username, department, documentId);

                if (nameAndPath == null) {
                    result.append("Document with id [".concat(documentId).concat("] not found."));
                } else {

                    String text = whisperHandler.convertAudioToText(nameAndPath.documentPath());

                    result.append(nameAndPath.documentName()).append(" [").append(documentId).append("]:\n");

                    result.append(text);
                }

                result.append("\n----------------------------------------------------------------------------------------------\n");
            }

            return new ToolResponse(
                    result.toString(),
                    List.of(),
                    false
            );
        } catch (Exception e) {
            IO.println(e);
            throw e;
        }
    }

    public String extractTextFromFile(Path filePath) throws Exception {
        return whisperHandler.convertAudioToText(filePath);
    }

    public String extractTextFromRawAudio(String base64_audio, String mimeType) throws Exception {
        return whisperHandler.convertAudioToText(base64_audio, mimeType);
    }
}
