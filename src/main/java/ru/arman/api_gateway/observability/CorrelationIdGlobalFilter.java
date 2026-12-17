package ru.arman.api_gateway.observability;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

@Component
public class CorrelationIdGlobalFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(CorrelationIdGlobalFilter.class);
    private static final String HEADER_NAME = "X-Correlation-Id";
    private static final Pattern VALID_CORRELATION_ID =
            Pattern.compile("[a-zA-Z0-9._-]{1,100}");

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String correlationId = resolveCorrelationId(
                exchange.getRequest().getHeaders().getFirst(HEADER_NAME)
        );
        long startedAt = System.nanoTime();

        ServerHttpRequest request = exchange.getRequest()
                .mutate()
                .headers(headers -> headers.set(HEADER_NAME, correlationId))
                .build();

        ServerWebExchange mutatedExchange = exchange.mutate()
                .request(request)
                .build();

        mutatedExchange.getResponse().beforeCommit(() -> {
            mutatedExchange.getResponse().getHeaders().set(HEADER_NAME, correlationId);
            return Mono.empty();
        });

        return chain.filter(mutatedExchange)
                .doOnSuccess(ignored -> logRequest(mutatedExchange, correlationId, startedAt, null))
                .doOnError(exception -> logRequest(mutatedExchange, correlationId, startedAt, exception));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    private String resolveCorrelationId(String incomingCorrelationId) {
        if (incomingCorrelationId != null
                && VALID_CORRELATION_ID.matcher(incomingCorrelationId).matches()) {
            return incomingCorrelationId;
        }

        return UUID.randomUUID().toString();
    }

    private void logRequest(
            ServerWebExchange exchange,
            String correlationId,
            long startedAt,
            Throwable exception
    ) {
        long durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt);
        HttpStatusCode status = exchange.getResponse().getStatusCode();
        String statusCode = status != null
                ? Integer.toString(status.value())
                : exception != null ? "unresolved" : Integer.toString(HttpStatus.OK.value());
        String errorType = exception != null ? exception.getClass().getSimpleName() : "none";
        String route = resolveRoute(exchange.getRequest().getURI().getPath());

        log.info(
                "http_server_request method={} route={} status={} duration_ms={} correlation_id={} error_type={}",
                exchange.getRequest().getMethod(),
                route,
                statusCode,
                durationMs,
                correlationId,
                errorType
        );
    }

    private String resolveRoute(String path) {
        if (path.equals("/api/v1/profiles") || path.startsWith("/api/v1/profiles/")) {
            return "/api/v1/profiles/**";
        }
        if (path.equals("/api/v1/accounts") || path.startsWith("/api/v1/accounts/")) {
            return "/api/v1/accounts/**";
        }
        return "UNMATCHED";
    }
}
