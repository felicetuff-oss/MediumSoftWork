package com.library.management.controller;

import com.library.management.ApiResponse;
import com.library.management.model.AppModels;
import com.library.management.model.Reader;
import com.library.management.service.ReaderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/readers")
public class ReaderController {

  private final ReaderService readerService;

  public ReaderController(ReaderService readerService) {
    this.readerService = readerService;
  }

  @GetMapping
  public ResponseEntity<ApiResponse<List<Reader>>> listReaders(@RequestParam(required = false) String keyword) {
    return ResponseEntity.ok(ApiResponse.success("读者列表加载成功。", readerService.listReaders(keyword)));
  }

  @PostMapping
  public ResponseEntity<ApiResponse<Reader>> addReader(@Valid @RequestBody AppModels.ReaderRequest request) {
    return ResponseEntity.ok(ApiResponse.success("新增读者成功。", readerService.addReader(request)));
  }

  @PutMapping("/{id}")
  public ResponseEntity<ApiResponse<Object>> updateReader(@PathVariable Long id, @Valid @RequestBody AppModels.ReaderRequest request) {
    readerService.updateReader(id, request);
    return ResponseEntity.ok(ApiResponse.success("修改读者成功。", null));
  }

  @PostMapping("/{id}/disable")
  public ResponseEntity<ApiResponse<Object>> disableReader(@PathVariable Long id) {
    readerService.disableReader(id);
    return ResponseEntity.ok(ApiResponse.success("禁用读者成功。", null));
  }

  @PostMapping("/{id}/enable")
  public ResponseEntity<ApiResponse<Object>> enableReader(@PathVariable Long id) {
    readerService.enableReader(id);
    return ResponseEntity.ok(ApiResponse.success("启用读者成功。", null));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<ApiResponse<Object>> deleteReader(@PathVariable Long id) {
    readerService.deleteReader(id);
    return ResponseEntity.ok(ApiResponse.success("删除读者成功。", null));
  }
}

