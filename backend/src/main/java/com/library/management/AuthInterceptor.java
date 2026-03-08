package com.library.management;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.management.service.AuthTokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Component
public class AuthInterceptor implements HandlerInterceptor {

  private final AuthTokenService authTokenService;
  private final ObjectMapper objectMapper;

  public AuthInterceptor(AuthTokenService authTokenService, ObjectMapper objectMapper) {
    this.authTokenService = authTokenService;
    this.objectMapper = objectMapper;
  }

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
    if (HttpMethod.OPTIONS.matches(request.getMethod())) {
      return true;
    }

    String authorization = request.getHeader("Authorization");
    String token = extractBearerToken(authorization);
    if (authTokenService.isValid(token)) {
      return true;
    }

    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    response.setCharacterEncoding("UTF-8");
    response.getWriter().write(objectMapper.writeValueAsString(
      ApiResponse.failure("\u672a\u767b\u5f55\u6216\u767b\u5f55\u5df2\u5931\u6548\uff0c\u8bf7\u91cd\u65b0\u767b\u5f55\u3002")
    ));
    return false;
  }

  private String extractBearerToken(String authorization) {
    if (authorization == null) {
      return null;
    }

    String prefix = "Bearer ";
    if (!authorization.startsWith(prefix)) {
      return null;
    }

    String token = authorization.substring(prefix.length()).trim();
    return token.isEmpty() ? null : token;
  }
}

@Configuration
class WebConfig implements WebMvcConfigurer {

  private final AuthInterceptor authInterceptor;

  WebConfig(AuthInterceptor authInterceptor) {
    this.authInterceptor = authInterceptor;
  }

  @Override
  public void addCorsMappings(CorsRegistry registry) {
    registry.addMapping("/api/**")
      .allowedOriginPatterns("*")
      .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
      .allowedHeaders("*")
      .allowCredentials(false);
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(authInterceptor)
      .addPathPatterns("/api/**")
      .excludePathPatterns("/api/admin/login");
  }
}
