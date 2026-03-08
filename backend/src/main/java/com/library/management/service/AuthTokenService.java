package com.library.management.service;

import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthTokenService {

  private final Set<String> validTokens = ConcurrentHashMap.newKeySet();

  public void register(String token) {
    validTokens.add(token);
  }

  public boolean isValid(String token) {
    return token != null && validTokens.contains(token);
  }
}

