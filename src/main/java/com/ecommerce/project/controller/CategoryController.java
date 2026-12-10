package com.ecommerce.project.controller;

import org.springframework.http.HttpStatus;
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

import com.ecommerce.project.config.AppConstants;
import com.ecommerce.project.payload.CategoryDto;
import com.ecommerce.project.payload.CategoryResponse;
import com.ecommerce.project.service.CategoryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class CategoryController {

	private CategoryService categoryService;

	public CategoryController(CategoryService categoryService) {
		this.categoryService = categoryService;
	}

	@GetMapping("/public/categories")
	public ResponseEntity<CategoryResponse> getAllCategories(@RequestParam(name = "pageNumber",defaultValue = AppConstants.PAGE_NUMBER,required = false) Integer pageNumber,
			@RequestParam(name = "pageSize",defaultValue = AppConstants.PAGE_SIZE,required = false) Integer pageSize,@RequestParam(name = "sortBy",defaultValue = AppConstants.SORT_CATEGORIES_BY,required = false) String sortBy,
			@RequestParam(name="sortOrder",defaultValue = AppConstants.SORT_DIR,required = false) String sortOrder) {

		CategoryResponse categories = categoryService.getAllCategory(pageNumber, pageSize,sortBy,sortOrder);
		return ResponseEntity.status(HttpStatus.OK).body(categories);

	}

	@PostMapping("/public/categories")
	public ResponseEntity<CategoryDto> createCatogories(@Valid @RequestBody CategoryDto categoryDto) {

		CategoryDto createdCategory = categoryService.createCategory(categoryDto);
		return ResponseEntity.status(HttpStatus.OK).body(createdCategory);

	}

	@DeleteMapping("/admin/{categoryId}")
	public ResponseEntity<CategoryDto> deleteCategory(@PathVariable Long categoryId) {

		CategoryDto deletedCategory = categoryService.deleteCategory(categoryId);
		return ResponseEntity.status(HttpStatus.OK).body(deletedCategory);
	}

	@PutMapping("/public/categories/{categoryId}")
	public ResponseEntity<CategoryDto> updateCategory(@Valid @RequestBody CategoryDto categoryDto,
			@PathVariable Long categoryId) {

		CategoryDto updatedCategory = categoryService.updateCategory(categoryDto, categoryId);
		return ResponseEntity.status(HttpStatus.NO_CONTENT).body(updatedCategory);

	}

}
