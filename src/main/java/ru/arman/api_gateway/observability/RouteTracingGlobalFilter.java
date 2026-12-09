package ru.arman.api_gateway.observability;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class RouteTracingGlobalFilter implements GlobalFilter, Ordered {

    private static final String OBSERVABILITY_ROUTE_METADATA_KEY = "observability-route";

    private final Tracer tracer;

    public RouteTracingGlobalFilter(Tracer tracer) {
        this.tracer = tracer;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return Mono.defer(() -> {
            Route route = exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR);

            if (route != null) {
                Object routeTemplateValue = route.getMetadata().get(OBSERVABILITY_ROUTE_METADATA_KEY);
                Span currentSpan = tracer.currentSpan();

                if (routeTemplateValue instanceof String routeTemplate && currentSpan != null) {
                    HttpMethod method = exchange.getRequest().getMethod();
                    String methodName = method != null ? method.name() : "HTTP";

                    currentSpan.name(methodName + " " + routeTemplate)
                            .tag("http.route", routeTemplate);
                }
            }

            return chain.filter(exchange);
        });
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
