package ru.arman.api_gateway.observability;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.reactive.observation.ServerRequestObservationContext;

@Configuration
public class GatewayTracingConfig {

    private static final String PROFILE_ROUTE_TEMPLATE = "/api/v1/profiles/**";

    @Bean
    public ObservationFilter gatewaySpanNameFilter() {
        return context -> {
            if (context instanceof ServerRequestObservationContext serverContext) {
                String path = serverContext.getCarrier().getURI().getPath();

                if (path.equals("/api/v1/profiles") || path.startsWith("/api/v1/profiles/")) {
                    String method = serverContext.getCarrier().getMethod().name();
                    context.setContextualName(method + " " + PROFILE_ROUTE_TEMPLATE);
                }
            }

            return context;
        };
    }
}
