package ru.rutmiit.aviachat.config;

import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.util.concurrent.TimeUnit;

@Configuration
@EnableConfigurationProperties({PythonBrainProperties.class, StorageProperties.class})
@RequiredArgsConstructor
public class WebClientConfig {

    private final PythonBrainProperties brainProps;

    @Bean
    public WebClient pythonBrainWebClient() {
        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS,
                        (int) brainProps.getConnectTimeout().toMillis())
                .responseTimeout(brainProps.getTimeout())
                .doOnConnected(conn -> conn.addHandlerLast(
                        new ReadTimeoutHandler(brainProps.getTimeout().toSeconds(), TimeUnit.SECONDS)));

        return WebClient.builder()
                .baseUrl(brainProps.getBaseUrl())
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .codecs(c -> c.defaultCodecs().maxInMemorySize(10 * 1024 * 1024))
                .build();
    }
}
