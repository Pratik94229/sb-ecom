package com.ecommerce.project.service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.modelmapper.ModelMapper;
import com.ecommerce.project.util.AuthUtil;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;
import com.ecommerce.project.exception.ApiException;
import com.ecommerce.project.exception.ResourceNotFoundException;
import com.ecommerce.project.model.Cart;
import com.ecommerce.project.model.CartItem;
import com.ecommerce.project.model.Product;
import com.ecommerce.project.payload.CartDto;
import com.ecommerce.project.payload.ProductDto;
import com.ecommerce.project.repository.CartItemRepository;
import com.ecommerce.project.repository.CartRepository;
import com.ecommerce.project.repository.ProductRepository;

@Service
public class CartServiceImpl implements CartService {

	private final AuthUtil authUtil;

	private final ProductRepository productRepository;

	final ModelMapper modelMapper;

	final CartRepository cartRepository;

	private final CartItemRepository cartItemRepository;

	CartServiceImpl(CartRepository cartRepository, ModelMapper modelMapper, ProductRepository productRepository,
			CartItemRepository cartItemRepository, AuthUtil authUtil) {
		this.cartRepository = cartRepository;
		this.modelMapper = modelMapper;
		this.productRepository = productRepository;
		this.cartItemRepository = cartItemRepository;
		this.authUtil = authUtil;
	}

	@Override
	public CartDto addProductToCart(Long productId, Integer quantity) {

		// find existing cart or create new one
		Cart cart = createCart();

		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

		CartItem cartItem = cartItemRepository.findCartItemByProductIdAndCartId(cart.getCartId(), productId);

		if (cartItem != null) {
			throw new ApiException("Product " + product.getProductName() + " already exists in the cart");
		}

		if (product.getQuantity() == 0) {
			throw new ApiException(product.getProductName() + " is not available");
		}

		if (product.getQuantity() < quantity) {
			throw new ApiException("Please, make an order of the " + product.getProductName()
					+ " less than or equal to the quantity " + product.getQuantity() + ".");
		}

		CartItem newCartItem = new CartItem();

		newCartItem.setProduct(product);
		newCartItem.setCart(cart);
		newCartItem.setQuantity(quantity);
		newCartItem.setDiscount(product.getDiscount());
		newCartItem.setProductPrice(product.getSpecialPrice());

		cartItemRepository.save(newCartItem);
		cart.getCartItems().add(newCartItem);
		product.setQuantity(product.getQuantity());
		cart.setTotalPrice(cart.getTotalPrice() + (product.getSpecialPrice() * quantity));

		cartRepository.save(cart);

		CartDto cartDTO = modelMapper.map(cart, CartDto.class);

		List<CartItem> cartItems = cart.getCartItems();

		Stream<ProductDto> productStream = cartItems.stream().map(item -> {
			ProductDto map = modelMapper.map(item.getProduct(), ProductDto.class);
			map.setQuantity(item.getQuantity());
			return map;
		});

		cartDTO.setProducts(productStream.toList());

		return cartDTO;
	}

	private Cart createCart() {
		Cart userCart = cartRepository.findCartByEmail(authUtil.loggedInEmail());
		if (userCart != null) {
			return userCart;
		}
		Cart cart = new Cart();
		cart.setTotalPrice(0.00);
		cart.setUser(authUtil.loggedInUser());
		Cart newCart = cartRepository.save(cart);
		return newCart;
	}

	@Override
	public List<CartDto> getAllCarts() {
		List<Cart> carts = cartRepository.findAll();

		if (carts.size() == 0) {
			throw new ApiException("No cart exists");
		}

		List<CartDto> cartDTOs = carts.stream().map(cart -> {
			CartDto cartDTO = modelMapper.map(cart, CartDto.class);

			List<ProductDto> products = cart.getCartItems().stream()
					.map(p -> modelMapper.map(p.getProduct(), ProductDto.class)).collect(Collectors.toList());

			cartDTO.setProducts(products);

			return cartDTO;

		}).collect(Collectors.toList());

		return cartDTOs;
	}

	@Override
	public CartDto getCart(String emailId, Long cartId) {

		Cart carts = cartRepository.findCartByEmailAndCartId(emailId, cartId);
		if (carts == null) {
			throw new ResourceNotFoundException("Cart", "cartId", cartId);
		}
		CartDto cartDto = modelMapper.map(carts, CartDto.class);

		carts.getCartItems().forEach(c -> c.getProduct().setQuantity(c.getQuantity()));

		List<ProductDto> products = carts.getCartItems().stream()
				.map(p -> modelMapper.map(p.getProduct(), ProductDto.class)).toList();

		cartDto.setProducts(products);

		return cartDto;
	}

	@Transactional
	@Override
	public CartDto updateProductQuantityInCart(Long productId, Integer quantity) {

		String emailId = authUtil.loggedInEmail();
		Cart userCart = cartRepository.findCartByEmail(emailId);
		Long cartId = userCart.getCartId();

		Cart cart = cartRepository.findById(cartId)
				.orElseThrow(() -> new ResourceNotFoundException("Cart", "cartId", cartId));

		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

		if (product.getQuantity() == 0) {
			throw new ApiException(product.getProductName() + " is not available");
		}

		if (product.getQuantity() < quantity) {
			throw new ApiException("Please, make an order of the " + product.getProductName()
					+ " less than or equal to the quantity " + product.getQuantity() + ".");
		}

		CartItem cartItem = cartItemRepository.findCartItemByProductIdAndCartId(cartId, productId);

		if (cartItem == null) {
			throw new ApiException("Product " + product.getProductName() + " not available in the cart!!!");
		}

		// Calculate new quantity
		int newQuantity = cartItem.getQuantity() + quantity;

		// Validation to prevent negative quantities
		if (newQuantity < 0) {
			throw new ApiException("The resulting quantity cannot be negative.");
		}

		if (newQuantity == 0) {
			deleteProductFromCart(cartId, productId);
		} else {
			cartItem.setProductPrice(product.getSpecialPrice());
			cartItem.setQuantity(cartItem.getQuantity() + quantity);
			cartItem.setDiscount(product.getDiscount());
			cart.setTotalPrice(cart.getTotalPrice() + (cartItem.getProductPrice() * quantity));
			cartRepository.save(cart);
		}

		CartItem updatedItem = cartItemRepository.save(cartItem);
		if (updatedItem.getQuantity() == 0) {
			cartItemRepository.deleteById(updatedItem.getCartItemId());
		}

		CartDto cartDTO = modelMapper.map(cart, CartDto.class);

		List<CartItem> cartItems = cart.getCartItems();

		Stream<ProductDto> productStream = cartItems.stream().map(item -> {
			ProductDto prd = modelMapper.map(item.getProduct(), ProductDto.class);
			prd.setQuantity(item.getQuantity());
			return prd;
		});

		cartDTO.setProducts(productStream.toList());
		return cartDTO;
	}

	@Transactional
    @Override
    public String deleteProductFromCart(Long cartId, Long productId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "cartId", cartId));

        CartItem cartItem = cartItemRepository.findCartItemByProductIdAndCartId(cartId, productId);

        if (cartItem == null) {
            throw new ResourceNotFoundException("Product", "productId", productId);
        }

        cart.setTotalPrice(cart.getTotalPrice() -
                (cartItem.getProductPrice() * cartItem.getQuantity()));

        cartItemRepository.deleteCartItemByProductIdAndCartId(cartId, productId);

        return "Product " + cartItem.getProduct().getProductName() + " removed from the cart !!!";
    }


    @Override
    public void updateProductInCarts(Long cartId, Long productId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "cartId", cartId));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

        CartItem cartItem = cartItemRepository.findCartItemByProductIdAndCartId(cartId, productId);

        if (cartItem == null) {
            throw new ApiException("Product " + product.getProductName() + " not available in the cart!!!");
        }

        double cartPrice = cart.getTotalPrice()
                - (cartItem.getProductPrice() * cartItem.getQuantity());

        cartItem.setProductPrice(product.getSpecialPrice());

        cart.setTotalPrice(cartPrice
                + (cartItem.getProductPrice() * cartItem.getQuantity()));

        cartItem = cartItemRepository.save(cartItem);
    }
      
}
