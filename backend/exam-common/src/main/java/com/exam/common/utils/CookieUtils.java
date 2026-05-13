package com.exam.common.utils;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.exam.common.common.Constants;

public class CookieUtils {

    public static void setTokenCookie(HttpServletResponse response, String token) {
        Cookie cookie = new Cookie(Constants.TOKEN_COOKIE, token);
        cookie.setPath("/");
        cookie.setMaxAge(7200);
        cookie.setHttpOnly(false);
        response.addCookie(cookie);
    }

    public static String getTokenFromCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (Constants.TOKEN_COOKIE.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

    public static void clearTokenCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie(Constants.TOKEN_COOKIE, null);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }
}