package com.library.management.controller;

import com.library.management.ApiResponse;
import com.library.management.model.AppModels;
import com.library.management.model.Category;
import com.library.management.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

  private final CategoryService categoryService;

  public CategoryController(CategoryService categoryService) {
    this.categoryService = categoryService;
  }

  @GetMapping
  public ResponseEntity<ApiResponse<List<Category>>> listCategories() {
    return ResponseEntity.ok(ApiResponse.success("分类列表加载成功。", categoryService.listCategories()));
  }

  @PostMapping
  public ResponseEntity<ApiResponse<Category>> addCategory(@Valid @RequestBody AppModels.CategoryRequest request) {
    return ResponseEntity.ok(ApiResponse.success("新增分类成功。", categoryService.addCategory(request)));
  }

  @PutMapping("/{id}")
  public ResponseEntity<ApiResponse<Object>> updateCategory(@PathVariable Long id, @Valid @RequestBody AppModels.CategoryRequest request) {
    categoryService.updateCategory(id, request);
    return ResponseEntity.ok(ApiResponse.success("修改分类成功。", null));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<ApiResponse<Object>> deleteCategory(@PathVariable Long id) {
    categoryService.deleteCategory(id);
    return ResponseEntity.ok(ApiResponse.success("删除分类成功。", null));
  }
}

