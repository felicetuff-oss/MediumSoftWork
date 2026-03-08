package com.library.management.service;

import com.library.management.BusinessException;
import com.library.management.mapper.AdminMapper;
import com.library.management.model.Admin;
import com.library.management.model.AppModels;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AdminService {

  private final AdminMapper adminMapper;
  private final AuthTokenService authTokenService;

  public AdminService(AdminMapper adminMapper, AuthTokenService authTokenService) {
    this.adminMapper = adminMapper;
    this.authTokenService = authTokenService;
  }

  public AppModels.LoginResponse login(AppModels.LoginRequest request) {
    Admin admin = adminMapper.findByUsernameAndPassword(request.getUsername(), request.getPassword());
    if (admin == null) {
      throw new BusinessException("\u767b\u5f55\u5931\u8d25\uff0c\u8bf7\u68c0\u67e5\u8d26\u53f7\u6216\u5bc6\u7801\u3002");
    }

    String token = UUID.randomUUID().toString();
    authTokenService.register(token);
    return new AppModels.LoginResponse(token);
  }
}
