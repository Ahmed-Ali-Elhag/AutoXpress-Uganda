package com.autoxpress.app.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;

import java.util.Locale;

/**
 * Configures:
 * 1) Bilingual support (English default + Arabic via ?lang=ar / ?lang=en stored in HttpSession).
 * 2) Theme switcher (Light Mode default + Dark Mode via ?theme=dark / ?theme=light stored in HttpSession).
 * 3) Simple session-based login guard backed by the MySQL `login` table.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Bean
    public LocaleResolver localeResolver() {
        SessionLocaleResolver resolver = new SessionLocaleResolver();
        resolver.setDefaultLocale(Locale.ENGLISH);
        return resolver;
    }

    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName("lang");
        return interceptor;
    }

    @Bean
    public HandlerInterceptor themeInterceptor() {
        return new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                String themeParam = request.getParameter("theme");
                if ("dark".equalsIgnoreCase(themeParam) || "light".equalsIgnoreCase(themeParam)) {
                    request.getSession(true).setAttribute("THEME", themeParam.toLowerCase());
                }
                return true;
            }
        };
    }

    @Bean
    public HandlerInterceptor authInterceptor() {
        return new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
                    throws Exception {
                HttpSession session = request.getSession(false);
                if (session != null && Boolean.TRUE.equals(session.getAttribute("LOGGED_IN"))) {
                    return true;
                }
                response.sendRedirect("/login");
                return false;
            }
        };
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(localeChangeInterceptor());
        registry.addInterceptor(themeInterceptor());
        registry.addInterceptor(authInterceptor())
                .addPathPatterns("/**")
                .excludePathPatterns("/login", "/logout", "/css/**", "/favicon.svg", "/favicon.ico", "/error");
    }
}
