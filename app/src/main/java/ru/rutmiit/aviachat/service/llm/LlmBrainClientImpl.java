package ru.rutmiit.aviachat.service.llm;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import ru.rutmiit.aviachat.model.exception.BrainUnavailableException;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class LlmBrainClientImpl implements LlmBrainClient {

    private final WebClient pythonBrainWebClient;

    @Override
    public BrainAskResponseDto ask(BrainAskRequestDto request) {
        log.info("Brain.ask: session={}, msg_len={}, history_size={}, provider={}",
                request.getSessionId(),
                request.getUserMessage() != null ? request.getUserMessage().length() : 0,
                request.getHistory() != null ? request.getHistory().size() : 0,
                request.getProvider());

        try {
            BrainAskResponseDto response = pythonBrainWebClient.post()
                    .uri("/ask")
                    .bodyValue(request)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, this::toBrainUnavailable)
                    .bodyToMono(BrainAskResponseDto.class)
                    .block();

            if (response == null) {
                throw new BrainUnavailableException("Brain ответил null");
            }
            log.info("Brain.ask response: agent={}, elapsed_ms={}",
                    response.getMeta() != null ? response.getMeta().path("agent_used").asText(null) : null,
                    response.getMeta() != null ? response.getMeta().path("elapsed_ms").asText(null) : null);
            return response;
        } catch (WebClientRequestException ex) {
            log.error("Brain недоступен (сеть): {}", ex.getMessage());
            throw new BrainUnavailableException("AI-сервис недоступен", ex);
        } catch (WebClientResponseException ex) {
            log.error("Brain вернул ошибку: {} {}", ex.getStatusCode(), ex.getResponseBodyAsString());
            throw new BrainUnavailableException("AI-сервис вернул ошибку: " + ex.getStatusCode(), ex);
        }
    }

    @Override
    public BrainTranscribeResponseDto transcribe(byte[] audioBytes, String filename, String contentType) {
        int size = audioBytes != null ? audioBytes.length : 0;
        log.info("Brain.transcribe: file={}, content_type={}, bytes={}", filename, contentType, size);

        MediaType partContentType = contentType != null
                ? MediaType.parseMediaType(contentType) : MediaType.APPLICATION_OCTET_STREAM;

        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        builder.part("file", new ByteArrayResource(audioBytes) {
                    @Override
                    public String getFilename() {
                        return filename;
                    }
                })
                .contentType(partContentType);

        try {
            BrainTranscribeResponseDto response = pythonBrainWebClient.post()
                    .uri("/transcribe")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .bodyValue(builder.build())
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, this::toBrainUnavailable)
                    .bodyToMono(BrainTranscribeResponseDto.class)
                    .block();

            if (response == null) {
                throw new BrainUnavailableException("Brain ответил null на /transcribe");
            }
            log.info("Brain.transcribe response: text_len={}",
                    response.getText() != null ? response.getText().length() : 0);
            return response;
        } catch (WebClientRequestException ex) {
            log.error("Brain недоступен (сеть): {}", ex.getMessage());
            throw new BrainUnavailableException("AI-сервис недоступен", ex);
        } catch (WebClientResponseException ex) {
            log.error("Brain вернул ошибку: {} {}", ex.getStatusCode(), ex.getResponseBodyAsString());
            throw new BrainUnavailableException("AI-сервис вернул ошибку: " + ex.getStatusCode(), ex);
        }
    }

    @Override
    public byte[] synthesize(String text) {
        log.info("Brain.synthesize: text_len={}", text != null ? text.length() : 0);

        try {
            byte[] audio = pythonBrainWebClient.post()
                    .uri("/synthesize")
                    .bodyValue(Map.of("text", text))
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, this::toBrainUnavailable)
                    .bodyToMono(byte[].class)
                    .block();

            if (audio == null || audio.length == 0) {
                throw new BrainUnavailableException("Brain вернул пустой ответ на /synthesize");
            }
            log.info("Brain.synthesize response: bytes={}", audio.length);
            return audio;
        } catch (WebClientRequestException ex) {
            log.error("Brain недоступен (сеть): {}", ex.getMessage());
            throw new BrainUnavailableException("AI-сервис недоступен", ex);
        } catch (WebClientResponseException ex) {
            log.error("Brain вернул ошибку: {} {}", ex.getStatusCode(), ex.getResponseBodyAsString());
            throw new BrainUnavailableException("AI-сервис вернул ошибку: " + ex.getStatusCode(), ex);
        }
    }

    private Mono<? extends Throwable> toBrainUnavailable(ClientResponse resp) {
        return resp.bodyToMono(String.class)
                .defaultIfEmpty("")
                .map(body -> new BrainUnavailableException(
                        "Brain HTTP " + resp.statusCode() + ": " + body));
    }
}
