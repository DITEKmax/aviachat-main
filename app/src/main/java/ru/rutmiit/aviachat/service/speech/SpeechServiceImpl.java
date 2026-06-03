package ru.rutmiit.aviachat.service.speech;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.rutmiit.aviachat.service.llm.LlmBrainClient;

@Service
@RequiredArgsConstructor
@Slf4j
public class SpeechServiceImpl implements SpeechService {

    private final LlmBrainClient brainClient;

    @Override
    public String recognize(byte[] audioBytes, String filename, String contentType) {
        log.info("Speech.recognize: file={}, content_type={}, bytes={}",
                filename, contentType, audioBytes != null ? audioBytes.length : 0);
        return brainClient.transcribe(audioBytes, filename, contentType).getText();
    }

    @Override
    public byte[] synthesize(String text) {
        log.info("Speech.synthesize: text_len={}", text != null ? text.length() : 0);
        return brainClient.synthesize(text);
    }
}
