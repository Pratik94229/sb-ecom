package com.ecommerce.project.service;

import java.util.List;
import java.util.stream.Collectors;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import com.ecommerce.project.exception.ApiException;
import com.ecommerce.project.exception.ResourceNotFoundException;
import com.ecommerce.project.model.Cart;
import com.ecommerce.project.model.Category;
import com.ecommerce.project.payload.CartDto;
import com.ecommerce.project.payload.CategoryDto;
import com.ecommerce.project.payload.CategoryResponse;
import com.ecommerce.project.payload.ProductDto;
import com.ecommerce.project.repository.CartRepository;
import com.ecommerce.project.repository.CategoryRepository;

@Service
public class CategoryServiceImpl implements CategoryService {

	private final CategoryRepository categoryRepository;

	private final ModelMapper modelMapper;
	

	CategoryServiceImpl(CategoryRepository categoryRepository, ModelMapper modelMapper) {
		this.categoryRepository = categoryRepository;
		this.modelMapper = modelMapper;
		
	}

	@Override
	public CategoryResponse getAllCategory(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {

		Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending()
				: Sort.by(sortBy).descending();

		PageRequest pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);

		Page<Category> categoryPage = categoryRepository.findAll(pageDetails);

		List<Category> categories = categoryPage.getContent();

		if (categories.isEmpty()) {
			throw new ApiException("No categories created till now");
		}

		List<CategoryDto> categoryDto = categories.stream()
				.map(category -> modelMapper.map(category, CategoryDto.class)).collect(Collectors.toList());

		CategoryResponse response = new CategoryResponse();
		response.setContent(categoryDto);
		response.setPageNumber(categoryPage.getNumber());
		response.setPageSize(categoryPage.getSize());
		response.setTotalElements(categoryPage.getTotalElements());
		response.setTotalPages(categoryPage.getTotalPages());
		response.setLastPage(categoryPage.isLast());
		return response;
	}

	@Override
	public CategoryDto createCategory(CategoryDto categoryDto) {

		Category category = modelMapper.map(categoryDto, Category.class);
		Category categoryByName = categoryRepository.findByCategoryName(category.getCategoryName());
		if (categoryByName != null) {
			throw new ApiException("Category with name " + categoryDto.getCategoryName() + " already exists !!!");
		}
		Category saveCategory = categoryRepository.save(category);

		CategoryDto savedCategoryDto = modelMapper.map(saveCategory, CategoryDto.class);

		return savedCategoryDto;
	}

	@Override
	public CategoryDto deleteCategory(Long categoryId) {

		Category category = categoryRepository.findById(categoryId)
				.orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", categoryId));
		CategoryDto categoryDto = modelMapper.map(category, CategoryDto.class);
		categoryRepository.delete(category);
		return categoryDto;
	}

	@Override
	public CategoryDto updateCategory(CategoryDto categoryDto, Long categoryId) {

		Category category = categoryRepository.findById(categoryId)
				.orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", categoryId));

		category.setCategoryName(categoryDto.getCategoryName());
		Category savedCategory = categoryRepository.save(category);
		CategoryDto updatedCategoryDto = modelMapper.map(savedCategory, CategoryDto.class);

		return  updatedCategoryDto;

	}

	
}
