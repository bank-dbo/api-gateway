package ru.arman.api_gateway.security;

import org.springframework.http.HttpMethod;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.stereotype.Component;

@Component
public class RouteSecurityConfig {

    public void configure(
            ServerHttpSecurity.AuthorizeExchangeSpec exchange
    ) {
        exchange
                // Публичные Actuator endpoints для внутреннего мониторинга
                .pathMatchers(
                        "/actuator/health",
                        "/actuator/health/**",
                        "/actuator/prometheus"
                ).permitAll()

                // Профиль
                .pathMatchers(HttpMethod.GET,
                        "/api/v1/profiles/me")
                .hasAuthority("SCOPE_profile.read")

                .pathMatchers(HttpMethod.POST,
                        "/api/v1/profiles")
                .hasAuthority("SCOPE_profile.write")

                .pathMatchers(HttpMethod.PUT,
                        "/api/v1/profiles/me")
                .hasAuthority("SCOPE_profile.write")

                // Контакты
                .pathMatchers(HttpMethod.GET,
                        "/api/v1/profiles/me/contacts")
                .hasAuthority("SCOPE_contacts.read")

                .pathMatchers(HttpMethod.POST,
                        "/api/v1/profiles/me/contacts")
                .hasAuthority("SCOPE_contacts.write")

                .pathMatchers(HttpMethod.POST,
                        "/api/v1/profiles/me/contacts/*/change-requests")
                .hasAuthority("SCOPE_contacts.write")

                .pathMatchers(HttpMethod.PUT,
                        "/api/v1/profiles/me/contacts/*")
                .hasAuthority("SCOPE_contacts.write")

                .pathMatchers(HttpMethod.POST,
                        "/api/v1/profiles/me/contacts/change-requests/*/verify")
                .hasAuthority("SCOPE_contacts.verify")

                .pathMatchers(HttpMethod.POST,
                        "/api/v1/profiles/me/contacts/change-requests/*/resend-otp")
                .hasAuthority("SCOPE_contacts.verify")

                .pathMatchers(HttpMethod.DELETE,
                        "/api/v1/profiles/me/contacts/*")
                .hasAuthority("SCOPE_contacts.delete")

                // Адреса
                .pathMatchers(HttpMethod.GET,
                        "/api/v1/profiles/me/addresses")
                .hasAuthority("SCOPE_addresses.read")

                .pathMatchers(HttpMethod.POST,
                        "/api/v1/profiles/me/addresses")
                .hasAuthority("SCOPE_addresses.write")

                .pathMatchers(HttpMethod.PUT,
                        "/api/v1/profiles/me/addresses/*")
                .hasAuthority("SCOPE_addresses.write")

                .pathMatchers(HttpMethod.DELETE,
                        "/api/v1/profiles/me/addresses/*")
                .hasAuthority("SCOPE_addresses.delete")

                // Аудит
                .pathMatchers(HttpMethod.GET,
                        "/api/v1/profiles/me/audit")
                .hasAuthority("SCOPE_profile.read")

                // Счета и остатки
                .pathMatchers(HttpMethod.GET,
                        "/api/v1/accounts", "/api/v1/accounts/**")
                .hasAuthority("SCOPE_account.read")

                .anyExchange().denyAll();
    }
}
