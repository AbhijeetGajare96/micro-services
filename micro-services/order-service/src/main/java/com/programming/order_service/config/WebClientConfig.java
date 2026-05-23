package com.programming.order_service.config;

import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Configuration
public class WebClientConfig {

    @Bean
    @LoadBalanced
    public WebClient.Builder webClientBuilder() {
        // 1. Optimize connection pool to prevent stale connection errors
        ConnectionProvider provider = ConnectionProvider.builder("fixed-pool")
                .maxConnections(100)
                .maxIdleTime(Duration.ofSeconds(30))  // Evict idle connections early
                .maxLifeTime(Duration.ofSeconds(60))  // Max lifespan of any connection
                .evictInBackground(Duration.ofSeconds(30))
                .build();

        // 2. Set explicit timeout thresholds
        HttpClient httpClient = HttpClient.create(provider)
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5000) // Connection timeout: 5s
                .responseTimeout(Duration.ofSeconds(15))            // Total response wait time: 15s
                .doOnConnected(conn -> conn
                        .addHandlerLast(new ReadTimeoutHandler(15, TimeUnit.SECONDS))   // Read timeout: 15s
                        .addHandlerLast(new WriteTimeoutHandler(15, TimeUnit.SECONDS))); // Write timeout: 15s

        // 3. Attach configured client to the load-balanced builder
        return WebClient.builder()
                .clientConnector(new ReactorClientHttpConnector(httpClient));
    }
}