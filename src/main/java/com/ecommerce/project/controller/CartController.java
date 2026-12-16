package com.ecommerce.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.project.payload.CartDto;
import com.ecommerce.project.payload.ProductDto;
import com.ecommerce.project.service.CartService;

@RestController
@RequestMapping("/api")
public class CartController {
	
	final CartService cartService;


	CartController(CartService cartService) {
		this.cartService = cartService;
	}
	
	
	@PostMapping("/cart/products/{productId}/quantity/{quantity}")
	ResponseEntity<CartDto> addProductToCart(@PathVariable Long productId,@PathVariable Integer quantity){
		
		CartDto cartDto = cartService.addProductToCart(productId,quantity);
		return ResponseEntity.status(HttpStatus.CREATED ).body(cartDto);
		
	}

}
