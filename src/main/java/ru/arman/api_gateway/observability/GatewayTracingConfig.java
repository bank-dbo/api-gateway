package ru.arman.api_gateway.observability;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.reactive.observation.ServerRequestObservationContext;

@Configuration
public class GatewayTracingConfig {

    private static final String PROFILE_ROUTE_TEMPLATE = "/api/v1/profiles/**";
    private static final String ACCOUNT_ROUTE_TEMPLATE = "/api/v1/accounts/**";

    @Bean
    public ObservationFilter gatewaySpanNameFilter() {
        return context -> {
            if (context instanceof ServerRequestObservationContext serverContext) {
                String path = serverContext.getCarrier().getURI().getPath();
                String routeTemplate = resolveRouteTemplate(path);

                if (routeTemplate != null) {
                    String method = serverContext.getCarrier().getMethod().name();
                    context.setContextualName(method + " " + routeTemplate);
                }
            }
            return context;
        };
    }

    private String resolveRouteTemplate(String path) {
        if (path.equals("/api/v1/profiles") || path.startsWith("/api/v1/profiles/")) {
            return PROFILE_ROUTE_TEMPLATE;
        }
        if (path.equals("/api/v1/accounts") || path.startsWith("/api/v1/accounts/")) {
            return ACCOUNT_ROUTE_TEMPLATE;
        }
        return null;
    }
}
