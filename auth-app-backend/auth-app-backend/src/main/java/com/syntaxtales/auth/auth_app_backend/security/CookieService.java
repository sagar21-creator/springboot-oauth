package com.syntaxtales.auth.auth_app_backend.security;

import jakarta.servlet.http.HttpServletResponse;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@Getter
@Setter
public class CookieService {

    private final String refreshTokenCookieName;
    private final boolean cookieHttpOnly;
    private final boolean cookieSecure;
    private final String cookieDomain;
    private final String cookieSameSize;

    private final Logger logger =
            org.slf4j.LoggerFactory.getLogger(CookieService.class);


    public CookieService(
            @Value("${security.jwt.refresh-token-cookie-name}")String refreshTokenCookieName,
            @Value("${security.jwt.cookie-http-only}")boolean cookieHttpOnly,
            @Value("${security.jwt.cookie-secure}")boolean cookieSecure,
            @Value("${security.jwt.cookie-domain}")String cookieDomain,
            @Value("${security.jwt.cookie-same-size}") String cookieSameSize
    ) {
        this.refreshTokenCookieName = refreshTokenCookieName;
        this.cookieHttpOnly = cookieHttpOnly;
        this.cookieSecure = cookieSecure;
        this.cookieDomain = cookieDomain;
        this.cookieSameSize = cookieSameSize;
    }


   // create method to attach cookie to response

    public void attachRefreshCookie(HttpServletResponse response, String value, int maxAge){
        logger.info("Attaching cookie with name: {} and value: [PROTECTED]",
                refreshTokenCookieName, value);



        var responseCookieBuilder = ResponseCookie.from(refreshTokenCookieName, value)
                .httpOnly(cookieHttpOnly)
                .secure(cookieSecure)
                .path("/")
                .maxAge(maxAge)
                .sameSite(cookieSameSize);
        if (cookieDomain != null && !cookieDomain.isBlank()) {
            responseCookieBuilder.domain(cookieDomain);
        }

        ResponseCookie responseCookie = responseCookieBuilder.build();
        response.addHeader(HttpHeaders.SET_COOKIE, responseCookie.toString());

    }

    //clear refresh cookie

    public void clearRefreshCookie(HttpServletResponse response){
        ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(refreshTokenCookieName, "")
                .maxAge(0)
                .httpOnly(cookieHttpOnly)
                .path("/")
                .sameSite(cookieSameSize)
                .secure(cookieSecure);
        if(cookieDomain!=null && !cookieDomain.isBlank()){
            builder.domain(cookieDomain);
        }

        ResponseCookie responseCookie = builder.build();
        response.addHeader(HttpHeaders.SET_COOKIE, responseCookie.toString());

    }


    public void addNoStoreHeader(HttpServletResponse response){
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-storm");
        response.setHeader("Pragma", "no-cache");
    }


}
