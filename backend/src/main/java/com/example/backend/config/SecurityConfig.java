//package com.example.backend.config;
//
//import com.example.backend.config.CustomOAuth2SuccessHandler;
//import com.example.backend.controller.AuthController;
//import com.example.backend.repository.UserRepository;
//import jakarta.servlet.http.HttpSession;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.Customizer;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.web.SecurityFilterChain;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
//
//@Configuration
//@EnableWebSecurity
//public class SecurityConfig {
//
//    private final UserRepository userRepository;
//    private final CustomOAuth2SuccessHandler customOAuth2SuccessHandler;
//
//    public SecurityConfig(UserRepository userRepository, CustomOAuth2SuccessHandler customOAuth2SuccessHandler) {
//        this.userRepository = userRepository;
//        this.customOAuth2SuccessHandler = customOAuth2SuccessHandler;
//    }
//
//    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
//
//    @Value("${frontend.url}")
//    private String frontendUrl;
//
//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//        http
//                .cors(Customizer.withDefaults())
//                .csrf(csrf -> csrf.disable())
//                .authorizeHttpRequests(auth -> auth
//                        .requestMatchers("/",
//                                "/create-account",
//                                "/api/users/check-user",
//                                "/api/auth/**"
//                        ).permitAll()
//                        .requestMatchers("/oauth2/**", "/login/**", "/error").permitAll()
//                        .requestMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**").permitAll()
//                        .anyRequest().authenticated()
//                )
//                .oauth2Login(oauth -> oauth
//                        .successHandler(customOAuth2SuccessHandler)
//                )
//                .logout(logout -> logout
//                        .logoutSuccessUrl(frontendUrl)
//                        .invalidateHttpSession(true)
//                        .deleteCookies("JSESSIONID")
//                        .clearAuthentication(true)
//                        .addLogoutHandler((request, response, authentication) -> {
//                            HttpSession session = request.getSession(false);
//                            if (session != null) {
//                                session.invalidate(); // force clear everything
//                                logger.info("Session invalidated on logout");
//                            }
//                            if (authentication != null) {
//                                logger.info("User logged out: " + authentication.getName());
//                            }
//                        })
//                );
//
//        return http.build();
//    }
//}

package com.example.backend.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomOAuth2SuccessHandler successHandler;
    private final ClientRegistrationRepository clientRegistrationRepository;

    private static final Logger logger =
            LoggerFactory.getLogger(SecurityConfig.class);

    @Value("${frontend.url}")
    private String frontendUrl;

    public SecurityConfig(CustomOAuth2SuccessHandler successHandler,
                          ClientRegistrationRepository clientRegistrationRepository) {
        this.successHandler = successHandler;
        this.clientRegistrationRepository = clientRegistrationRepository;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())

                // 🔐 AUTHORIZATION
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/",
                                "/create-account",
                                "/api/users/check-user",
                                "/api/auth/**"
                        ).permitAll()

                        .requestMatchers("/oauth2/**", "/login/**", "/error").permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        .anyRequest().authenticated()
                )

                // 🔥 API vs Browser behavior
                .exceptionHandling(ex -> ex
                        .defaultAuthenticationEntryPointFor(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                                new AntPathRequestMatcher("/api/**")
                        )
                        .defaultAuthenticationEntryPointFor(
                                new LoginUrlAuthenticationEntryPoint("/oauth2/authorization/google"),
                                new AntPathRequestMatcher("/**")
                        )
                )

                // 🔥 GOOGLE OAUTH
                .oauth2Login(oauth -> oauth
                        .authorizationEndpoint(auth -> auth
                                .authorizationRequestResolver(
                                        customAuthorizationRequestResolver(clientRegistrationRepository)
                                )
                        )
                        .successHandler(successHandler)
                )

                // 🔓 LOGOUT
                .logout(logout -> logout
                        .logoutSuccessUrl(frontendUrl)
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .clearAuthentication(true)
                        .addLogoutHandler((request, response, authentication) -> {
                            HttpSession session = request.getSession(false);
                            if (session != null) {
                                session.invalidate();
                                logger.info("Session invalidated on logout");
                            }
                            if (authentication != null) {
                                logger.info("User logged out: {}", authentication.getName());
                            }
                        })
                );

        return http.build();
    }

    // 🔥 Force Google account selection every time
    private OAuth2AuthorizationRequestResolver customAuthorizationRequestResolver(
            ClientRegistrationRepository repo) {

        DefaultOAuth2AuthorizationRequestResolver defaultResolver =
                new DefaultOAuth2AuthorizationRequestResolver(
                        repo, "/oauth2/authorization"
                );

        return new OAuth2AuthorizationRequestResolver() {

            @Override
            public OAuth2AuthorizationRequest resolve(HttpServletRequest request) {
                return customize(defaultResolver.resolve(request));
            }

            @Override
            public OAuth2AuthorizationRequest resolve(HttpServletRequest request,
                                                      String clientRegistrationId) {
                return customize(defaultResolver.resolve(request, clientRegistrationId));
            }

            private OAuth2AuthorizationRequest customize(OAuth2AuthorizationRequest req) {
                if (req == null) return null;

                Map<String, Object> params = new HashMap<>(req.getAdditionalParameters());

                // 🔥 KEY: always show account chooser
                params.put("prompt", "select_account");

                return OAuth2AuthorizationRequest.from(req)
                        .additionalParameters(params)
                        .build();
            }
        };
    }
}