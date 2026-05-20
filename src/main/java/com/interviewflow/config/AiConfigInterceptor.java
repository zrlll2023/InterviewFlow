package com.interviewflow.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AiConfigInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String apiKey = request.getHeader("X-AI-Key");
        String aiBaseUrl = request.getHeader("X-AI-Base-Url");
        String aiModel = request.getHeader("X-AI-Model");
        AiConfigHolder.set(apiKey, aiBaseUrl, aiModel);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        AiConfigHolder.clear();
    }
}
