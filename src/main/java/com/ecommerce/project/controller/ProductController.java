package com.ecommerce.project.controller;

import com.ecommerce.project.repository.ProductRepository;

import java.io.IOException;

import com.ecommerce.project.service.ProductService;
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
import org.springframework.web.multipart.MultipartFile;

import com.ecommerce.project.config.AppConstants;
import com.ecommerce.project.model.Product;
import com.ecommerce.project.payload.ProductDto;
import com.ecommerce.project.payload.ProductResponse;


import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class ProductController {

	private final ProductRepository productRepository;
	private final ProductService productService;

	ProductController(ProductService productService, ProductRepository productRepository) {
		this.productService = productService;
		this.productRepository = productRepository;
	}

	@PostMapping("/admin/category/{categoryId}/product")
	public ResponseEntity<ProductDto> addProduct(@Valid @RequestBody ProductDto productDto, @PathVariable Long categoryId) {

		ProductDto product = productService.addProduct(productDto, categoryId);
		return ResponseEntity.status(HttpStatus.CREATED).body(product);
	}

	@GetMapping("/public/products")
	public ResponseEntity<ProductResponse> getAllProducts(@RequestParam(name="pageNumber",defaultValue = AppConstants.PAGE_NUMBER)Integer pageNumber,
			@RequestParam(name="pageSize",defaultValue = AppConstants.PAGE_SIZE) Integer pageSize,
			@RequestParam(name = "sortBy",defaultValue = AppConstants.SORT_Products_BY) String sortBy , 
			@RequestParam(name="sortOrder",defaultValue = AppConstants.SORT_DIR ) String sortOrder) {

		ProductResponse response = productService.getAllProducts(pageNumber,pageSize,sortBy,sortOrder);

		return ResponseEntity.status(HttpStatus.OK).body(response);

	}

	@GetMapping("/public/category/{categoryId}/products")
	public ResponseEntity<ProductResponse> getProductByCategory(@PathVariable Long categoryId,@RequestParam(name="pageNumber",defaultValue = AppConstants.PAGE_NUMBER)Integer pageNumber,
			@RequestParam(name="pageSize",defaultValue = AppConstants.PAGE_SIZE) Integer pageSize,
			@RequestParam(name = "sortBy",defaultValue = AppConstants.SORT_Products_BY) String sortBy , 
			@RequestParam(name="sortOrder",defaultValue = AppConstants.SORT_DIR ) String sortOrder) {

		ProductResponse response = productService.searchByCategory(categoryId,pageNumber,pageSize,sortBy,sortOrder);

		return ResponseEntity.status(HttpStatus.OK).body(response);

	}

	@GetMapping("/public/products/keyword/{keyword}")
	public ResponseEntity<ProductResponse> getProductByKeyword(@PathVariable String keyword,@RequestParam(name="pageNumber",defaultValue = AppConstants.PAGE_NUMBER)Integer pageNumber,
			@RequestParam(name="pageSize",defaultValue = AppConstants.PAGE_SIZE) Integer pageSize,
			@RequestParam(name = "sortBy",defaultValue = AppConstants.SORT_Products_BY) String sortBy , 
			@RequestParam(name="sortOrder",defaultValue = AppConstants.SORT_DIR ) String sortOrder) {

		ProductResponse response = productService.searchProductByKeyword(keyword,pageNumber,pageSize,sortBy,sortOrder);

		return ResponseEntity.status(HttpStatus.FOUND).body(response);

	}

	@PutMapping("/admin/product/{productId}")
	public ResponseEntity<ProductDto> updateProduct(@Valid @RequestBody ProductDto productDto, @PathVariable Long productId) {

		ProductDto updatedProduct = productService.updateProduct(productDto, productId);

		return ResponseEntity.status(HttpStatus.CREATED).body(updatedProduct);

	}

	@DeleteMapping("/admin/product/{productId}")
	public ResponseEntity<ProductDto> DeleteProduct(@PathVariable Long productId) {

		ProductDto deletedProduct = productService.deleteProduct(productId);
		return ResponseEntity.status(HttpStatus.OK).body(deletedProduct);
	}

	@PostMapping("/products/{productId}/image")
	public ResponseEntity<ProductDto> updateProductImage(@PathVariable Long productId,
			@RequestParam("image") MultipartFile image) throws IOException {

		ProductDto updatedProduct = productService.updateProductImage(productId, image);

		return ResponseEntity.status(HttpStatus.OK).body(updatedProduct);

	}
}
