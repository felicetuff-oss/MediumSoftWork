package com.library.management.controller;

import com.library.management.ApiResponse;
import com.library.management.model.AppModels;
import com.library.management.service.BorrowService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/borrows")
public class BorrowController {

  private final BorrowService borrowService;

  public BorrowController(BorrowService borrowService) {
    this.borrowService = borrowService;
  }

  @GetMapping
  public ResponseEntity<ApiResponse<List<AppModels.BorrowListItem>>> listBorrows(
    @RequestParam(required = false) String status,
    @RequestParam(required = false) Long readerId
  ) {
    return ResponseEntity.ok(ApiResponse.success("借阅记录加载成功。", borrowService.listBorrows(status, readerId)));
  }

  @PostMapping
  public ResponseEntity<ApiResponse<Object>> addBorrow(@Valid @RequestBody AppModels.BorrowCreateRequest request) {
    borrowService.addBorrow(request);
    return ResponseEntity.ok(ApiResponse.success("借书成功。", null));
  }

  @PostMapping("/{id}/return")
  public ResponseEntity<ApiResponse<Object>> returnBook(@PathVariable Long id) {
    borrowService.returnBook(id);
    return ResponseEntity.ok(ApiResponse.success("还书成功。", null));
  }
}

