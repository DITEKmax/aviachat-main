package ru.rutmiit.aviachat.service.speech;

public interface SpeechService {

    String recognize(byte[] audioBytes, String filename, String contentType);

    byte[] synthesize(String text);
}
