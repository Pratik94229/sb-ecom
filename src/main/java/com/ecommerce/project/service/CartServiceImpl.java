package com.ecommerce.project.service;
import java.util.List;
import java.util.stream.Stream;
import org.modelmapper.ModelMapper;
import com.ecommerce.project.util.AuthUtil;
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

	CartServiceImpl(CartRepository cartRepository, ModelMapper modelMapper, ProductRepository productRepository, CartItemRepository cartItemRepository, AuthUtil authUtil) {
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
		Cart userCart = cartRepository.findCartByUser_Email(authUtil.loggedInEmail());
		if (userCart != null) {
			return userCart;
		}
		Cart cart = new Cart();
		cart.setTotalPrice(0.00);
		cart.setUser(authUtil.loggedInUser());
		Cart newCart = cartRepository.save(cart);
		return newCart;
	}
	
}
