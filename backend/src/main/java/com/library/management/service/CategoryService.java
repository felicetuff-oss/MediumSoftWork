package com.library.management.service;

import com.library.management.BusinessException;
import com.library.management.model.AppModels;
import com.library.management.model.Category;
import com.library.management.mapper.CategoryMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

  private final CategoryMapper categoryMapper;

  public CategoryService(CategoryMapper categoryMapper) {
    this.categoryMapper = categoryMapper;
  }

  public List<Category> listCategories() {
    return categoryMapper.findAll();
  }

  public Category addCategory(AppModels.CategoryRequest request) {
    String name = request.getName().trim();

    if (categoryMapper.findByName(name) != null) {
      throw new BusinessException("分类名称已存在。");
    }

    Category category = new Category();
    category.setName(name);
    categoryMapper.insert(category);
    return category;
  }

  public void updateCategory(Long id, AppModels.CategoryRequest request) {
    Category category = categoryMapper.findById(id);
    if (category == null) {
      throw new BusinessException("分类不存在。");
    }

    Category duplicate = categoryMapper.findByName(request.getName().trim());
    if (duplicate != null && !duplicate.getId().equals(id)) {
      throw new BusinessException("分类名称已存在。");
    }

    categoryMapper.updateName(id, request.getName().trim());
  }

  public void deleteCategory(Long id) {
    Category category = categoryMapper.findById(id);
    if (category == null) {
      throw new BusinessException("分类不存在。");
    }

    try {
      categoryMapper.deleteById(id);
    } catch (DataIntegrityViolationException exception) {
      throw new BusinessException("该分类下仍有关联图书，不能直接删除。");
    }
  }
}

