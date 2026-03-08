package com.library.management.controller;

import com.library.management.ApiResponse;
import com.library.management.model.BookModels;
import com.library.management.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books")
public class BookController {

  private final BookService bookService;

  public BookController(BookService bookService) {
    this.bookService = bookService;
  }

  @GetMapping
  public ResponseEntity<ApiResponse<BookModels.PageResponse>> listBooks(
    @RequestParam(required = false) String keyword,
    @RequestParam(required = false) String category,
    @RequestParam(required = false) Integer page,
    @RequestParam(required = false) Integer pageSize
  ) {
    BookModels.PageResponse data = bookService.listBooks(keyword, category, page, pageSize);
    return ResponseEntity.ok(ApiResponse.success("\u56fe\u4e66\u5217\u8868\u52a0\u8f7d\u6210\u529f\u3002", data));
  }

  @PostMapping
  public ResponseEntity<ApiResponse<BookModels.CreateResponse>> addBook(@Valid @RequestBody BookModels.CreateRequest request) {
    return ResponseEntity.ok(ApiResponse.success("\u65b0\u589e\u56fe\u4e66\u6210\u529f\u3002", bookService.addBook(request)));
  }

  @GetMapping("/{id}")
  public ResponseEntity<ApiResponse<BookModels.DetailResponse>> getBook(@PathVariable Long id) {
    return ResponseEntity.ok(ApiResponse.success("\u56fe\u4e66\u8be6\u60c5\u52a0\u8f7d\u6210\u529f\u3002", bookService.getBook(id)));
  }

  @PutMapping("/{id}")
  public ResponseEntity<ApiResponse<Object>> updateBook(@PathVariable Long id, @Valid @RequestBody BookModels.UpdateRequest request) {
    bookService.updateBook(id, request);
    return ResponseEntity.ok(ApiResponse.success("\u4fee\u6539\u6210\u529f\u3002", null));
  }

  @PatchMapping("/{id}/disable")
  public ResponseEntity<ApiResponse<Object>> disableBook(@PathVariable Long id) {
    bookService.disableBook(id);
    return ResponseEntity.ok(ApiResponse.success("\u4e0b\u67b6\u6210\u529f\u3002", null));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<ApiResponse<Object>> deleteBook(@PathVariable Long id) {
    bookService.deleteBook(id);
    return ResponseEntity.ok(ApiResponse.success("\u5220\u9664\u6210\u529f\u3002", null));
  }
}
