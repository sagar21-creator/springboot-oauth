package com.syntaxtales.auth.auth_app_backend.security;

import com.syntaxtales.auth.auth_app_backend.entities.Provider;
import com.syntaxtales.auth.auth_app_backend.entities.RefreshToken;
import com.syntaxtales.auth.auth_app_backend.entities.User;
import com.syntaxtales.auth.auth_app_backend.repositories.RefreshTokenRepository;
import com.syntaxtales.auth.auth_app_backend.repositories.UserRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.AllArgsConstructor;

import lombok.RequiredArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;
import java.util.UUID;



@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {


    private static final Logger logger =
            LoggerFactory.getLogger(OAuth2SuccessHandler.class);

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final CookieService cookieService;
    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${app.auth.frontend.success-redirect}")
    private String frontEndSuccessUrl;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws IOException {

        OAuth2AuthenticationToken token =
                (OAuth2AuthenticationToken) authentication;

        OAuth2User oAuth2User = token.getPrincipal();
        String registrationId = token.getAuthorizedClientRegistrationId();

        logger.info("OAuth2 provider: {}", registrationId);
        logger.info("OAuth2 attributes: {}", oAuth2User.getAttributes());

        User user;

        switch (registrationId) {

            case "google"-> {

                String googleId = oAuth2User
                        .getAttributes()
                        .getOrDefault("sub", "")
                        .toString();
                String email = (String) oAuth2User.getAttributes()
                        .getOrDefault("email", "");
                String name = (String) oAuth2User.getAttributes()
                        .getOrDefault("name", "");
                String picture = (String) oAuth2User.getAttributes()
                        .getOrDefault("picture", "");


                user = userRepository.findByEmail(email)
                        .orElseGet(() -> userRepository.save(
                                User.builder()
                                        .email(email)
                                        .name(name)
                                        .image(picture)
                                        .enable(true)
                                        .provider(Provider.GOOGLE)
                                        .providerId(googleId)
                                        .build()
                        ));
                break;
            }

            case "github"-> {

                String githubId = oAuth2User
                        .getAttributes()
                        .getOrDefault("id", "")
                        .toString();

                String name = (String) oAuth2User.getAttributes()
                        .getOrDefault("login", "");
                String picture = (String) oAuth2User.getAttributes()
                        .getOrDefault("avatar_url", "");

                String rawEmail = (String) oAuth2User.getAttributes()
                        .get("email");

                final String email = (rawEmail != null)
                        ? rawEmail
                        : githubId + "@users.noreply.github.com";
                user = userRepository.findByEmail(email)
                        .orElseGet(() -> userRepository.save(
                                User.builder()
                                        .email(email)
                                        .name(name)
                                        .image(picture)
                                        .enable(true)
                                        .provider(Provider.GITHUB)
                                        .providerId(githubId)
                                        .build()
                        ));
                break;
            }

            default->
                throw new IllegalStateException(
                        "Unsupported OAuth provider: " + registrationId
                );
        }

        // refresh :
        // user--> refresh token unko revoke



        // 🔐 Create refresh token
        String jti = UUID.randomUUID().toString();
        RefreshToken refreshTokenEntity = refreshTokenRepository.save(
                RefreshToken.builder()
                        .jti(jti)
                        .user(user)
                        .revoked(false)
                        .createdAt(Instant.now())
                        .expireAt(
                                Instant.now()
                                        .plusSeconds(jwtService.getRefreshTtlSeconds())
                        )
                        .build()


        );

        // 🔑 JWTs
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken =
                jwtService.generateRefreshToken(user, refreshTokenEntity.getJti());

        cookieService.attachRefreshCookie(
                response,
                refreshToken,
                (int) jwtService.getRefreshTtlSeconds()
        );

        response.sendRedirect(frontEndSuccessUrl);

    }
}
