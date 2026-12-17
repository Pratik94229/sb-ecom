package com.ecommerce.project.service;

import java.util.List;

import org.springframework.http.ResponseEntity;

import com.ecommerce.project.payload.CartDto;

public interface CartService {

	CartDto addProductToCart(Long productId, Integer quantity);

	List<CartDto> getAllCarts();

	CartDto getCart(String emailId, Long cartId);


	CartDto updateProductQuantityInCart(Long productId, Integer quantity);

	String deleteProductFromCart(Long cartId, Long productId);

	void updateProductInCarts(Long cartId, Long productId);

}
