package com.buy2gether.config;

import static org.springframework.security.config.Customizer.withDefaults;

import com.buy2gether.security.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.MvcRequestMatcher;
import org.springframework.web.servlet.handler.HandlerMappingIntrospector;
import tech.jhipster.config.JHipsterProperties;

@Configuration
@EnableMethodSecurity(securedEnabled = true)
public class SecurityConfiguration {

    private final JHipsterProperties jHipsterProperties;

    public SecurityConfiguration(JHipsterProperties jHipsterProperties) {
        this.jHipsterProperties = jHipsterProperties;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, MvcRequestMatcher.Builder mvc) throws Exception {
        http
            .cors(withDefaults())
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(authz ->
                // prettier-ignore
                authz
                    .requestMatchers(mvc.pattern(HttpMethod.POST, "/api/authenticate")).permitAll()
                    .requestMatchers(mvc.pattern(HttpMethod.POST, "/api/payments/youpi/webhook")).permitAll()
                    .requestMatchers(mvc.pattern(HttpMethod.GET, "/api/authenticate")).permitAll()
                    .requestMatchers(mvc.pattern("/api/register")).denyAll()
                .requestMatchers(mvc.pattern("/api/auth/**")).permitAll()
                    .requestMatchers(mvc.pattern("/api/activate")).permitAll()
                    .requestMatchers(mvc.pattern("/api/account/reset-password/init")).denyAll()
                    .requestMatchers(mvc.pattern("/api/account/reset-password/finish")).denyAll()
                    .requestMatchers(mvc.pattern("/api/admin/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                    .requestMatchers(mvc.pattern(HttpMethod.POST, "/api/products")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.POST, "/api/products/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PUT, "/api/products")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PUT, "/api/products/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PATCH, "/api/products")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PATCH, "/api/products/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.DELETE, "/api/products")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.DELETE, "/api/products/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.POST, "/api/categories")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.POST, "/api/categories/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PUT, "/api/categories")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PUT, "/api/categories/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PATCH, "/api/categories")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PATCH, "/api/categories/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.DELETE, "/api/categories")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.DELETE, "/api/categories/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.POST, "/api/price-tiers")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.POST, "/api/price-tiers/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PUT, "/api/price-tiers")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PUT, "/api/price-tiers/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PATCH, "/api/price-tiers")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PATCH, "/api/price-tiers/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.DELETE, "/api/price-tiers")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.DELETE, "/api/price-tiers/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.POST, "/api/price-events")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.POST, "/api/price-events/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PUT, "/api/price-events")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PUT, "/api/price-events/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PATCH, "/api/price-events")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PATCH, "/api/price-events/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.DELETE, "/api/price-events")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.DELETE, "/api/price-events/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.POST, "/api/user-profiles")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.POST, "/api/user-profiles/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PUT, "/api/user-profiles")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PUT, "/api/user-profiles/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PATCH, "/api/user-profiles")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PATCH, "/api/user-profiles/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.DELETE, "/api/user-profiles")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.DELETE, "/api/user-profiles/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.POST, "/api/supplier-profiles")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.POST, "/api/supplier-profiles/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PUT, "/api/supplier-profiles")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PUT, "/api/supplier-profiles/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PATCH, "/api/supplier-profiles")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PATCH, "/api/supplier-profiles/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.DELETE, "/api/supplier-profiles")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.DELETE, "/api/supplier-profiles/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.POST, "/api/societies")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.POST, "/api/societies/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PUT, "/api/societies")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PUT, "/api/societies/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PATCH, "/api/societies")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.PATCH, "/api/societies/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.DELETE, "/api/societies")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern(HttpMethod.DELETE, "/api/societies/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/announcements")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/announcements/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/authorities")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/authorities/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/campaigns")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/campaigns/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/cart-items")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/cart-items/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/customer-orders")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/customer-orders/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/invoice-lines")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/invoice-lines/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/invoices")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/invoices/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/notifications")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/notifications/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/order-lines")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/order-lines/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/price-events")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/price-events/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/price-plans")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/price-plans/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/recurring-orders")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/recurring-orders/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/supplier-profiles")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/supplier-profiles/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/user-profiles")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/user-profiles/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/users")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/users/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                .requestMatchers(mvc.pattern("/api/**")).authenticated()
                    .requestMatchers(mvc.pattern("/v3/api-docs/**")).hasAuthority(AuthoritiesConstants.ADMIN)
                    .requestMatchers(mvc.pattern("/management/health")).permitAll()
                    .requestMatchers(mvc.pattern("/management/health/**")).permitAll()
                    .requestMatchers(mvc.pattern("/management/info")).permitAll()
                    .requestMatchers(mvc.pattern("/management/prometheus")).permitAll()
                    .requestMatchers(mvc.pattern("/management/**")).hasAuthority(AuthoritiesConstants.ADMIN)
            )
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(exceptions ->
                exceptions
                    .authenticationEntryPoint(new BearerTokenAuthenticationEntryPoint())
                    .accessDeniedHandler(new BearerTokenAccessDeniedHandler())
            )
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(withDefaults()));
        return http.build();
    }

    @Bean
    MvcRequestMatcher.Builder mvc(HandlerMappingIntrospector introspector) {
        return new MvcRequestMatcher.Builder(introspector);
    }
}
