package com.ecommerce.project.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.project.model.Cart;
import com.ecommerce.project.payload.CartDto;
import com.ecommerce.project.payload.ProductDto;
import com.ecommerce.project.repository.CartRepository;
import com.ecommerce.project.service.CartService;
import com.ecommerce.project.util.AuthUtil;

@RestController
@RequestMapping("/api")
public class CartController {

	final CartService cartService;

	final CartRepository cartRepository;

	final AuthUtil authUtil;

	CartController(CartService cartService, AuthUtil authUtil, CartRepository cartRepository) {
		this.cartService = cartService;
		this.authUtil = authUtil;
		this.cartRepository = cartRepository;
	}

	@PostMapping("/cart/products/{productId}/quantity/{quantity}")
	public ResponseEntity<CartDto> addProductToCart(@PathVariable Long productId, @PathVariable Integer quantity) {

		CartDto cartDto = cartService.addProductToCart(productId, quantity);
		return ResponseEntity.status(HttpStatus.CREATED).body(cartDto);

	}

	@GetMapping("/carts")
	public ResponseEntity<List<CartDto>> getCarts() {

		List<CartDto> cartDtos = cartService.getAllCarts();
		return ResponseEntity.status(HttpStatus.OK).body(cartDtos);

	}

	@GetMapping("/carts/users/cart")
	public ResponseEntity<CartDto> getCartById() {
		String emailId = authUtil.loggedInEmail();
		Cart cart = cartRepository.findCartByEmail(emailId);
		Long cartId = cart.getCartId();
		CartDto cartDto = cartService.getCart(emailId, cartId);
		return ResponseEntity.status(HttpStatus.OK).body(cartDto);
	}

	@PutMapping("/cart/products/{productId}/quantity/{operation}")
	public ResponseEntity<CartDto> updateCartProduct(@PathVariable Long productId, @PathVariable String operation) {

		CartDto cartDto = cartService.updateProductQuantityInCart(productId,
				operation.equalsIgnoreCase("delete") ? -1 : 1);

		return ResponseEntity.status(HttpStatus.OK).body(cartDto);
	}

	@DeleteMapping("/carts/{cartId}/product/{productId}")
	public ResponseEntity<String> deleteProductFromCart(@PathVariable Long cartId, @PathVariable Long productId) {

		String status = cartService.deleteProductFromCart(cartId, productId);
		return new ResponseEntity<String>(status, HttpStatus.OK);
	}

}
