package com.ecommerce.project.service;
import java.util.List;

import org.springframework.web.bind.annotation.RequestParam;

import com.ecommerce.project.payload.CartDto;
import com.ecommerce.project.payload.CategoryDto;
import com.ecommerce.project.payload.CategoryResponse;



public interface CategoryService {
	
	CategoryResponse getAllCategory(Integer pageNumber,Integer pageSize,String sortBy,String sortOrder);
	CategoryDto createCategory(CategoryDto category);
	CategoryDto deleteCategory(Long categoryId);
	CategoryDto updateCategory(CategoryDto category , Long categoryId);

}
