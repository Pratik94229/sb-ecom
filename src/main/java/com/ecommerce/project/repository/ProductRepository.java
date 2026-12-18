package com.ecommerce.project.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.project.model.Category;
import com.ecommerce.project.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long>{

	List<Product> findByCategoryOrderByPriceAsc(Category category);

	Page<Product> findByProductNameContainingIgnoreCase(String keyword, Pageable pageable);

	Page<Product> findByCategory(Category category, Pageable pageable);

	Page<Product> findByCategoryOrderByPriceAsc(Category category, Pageable pageDetails);


}
