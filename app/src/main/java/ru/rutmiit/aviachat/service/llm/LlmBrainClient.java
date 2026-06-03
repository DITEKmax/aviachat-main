package ru.rutmiit.aviachat.service.llm;

public interface LlmBrainClient {

    BrainAskResponseDto ask(BrainAskRequestDto request);

    BrainTranscribeResponseDto transcribe(byte[] audioBytes, String filename, String contentType);

    byte[] synthesize(String text);
}
