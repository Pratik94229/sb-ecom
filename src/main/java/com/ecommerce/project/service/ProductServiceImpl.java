package com.ecommerce.project.service;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.ecommerce.project.exception.ResourceNotFoundException;
import com.ecommerce.project.model.Cart;
import com.ecommerce.project.model.Category;
import com.ecommerce.project.model.Product;
import com.ecommerce.project.payload.CartDto;
import com.ecommerce.project.payload.ProductDto;
import com.ecommerce.project.payload.ProductResponse;
import com.ecommerce.project.repository.CartRepository;
import com.ecommerce.project.repository.CategoryRepository;
import com.ecommerce.project.repository.ProductRepository;

@Service
public class ProductServiceImpl implements ProductService {

	private final CategoryRepository categoryRepository;
	private final ProductRepository productRepository;
	private final ModelMapper modelMapper;
	private final FileService fileService;
	private final CartRepository cartRepository;
	private final CartService cartService;

	@Value("${project.image}")
	private String path;

	public ProductServiceImpl(CategoryRepository categoryRepository, ModelMapper modelMapper,
			ProductRepository productRepository, FileService fileService, CartService cartService,
			CartRepository cartRepository) {

		this.categoryRepository = categoryRepository;
		this.modelMapper = modelMapper;
		this.productRepository = productRepository;
		this.fileService = fileService;
		this.cartService = cartService;
		this.cartRepository = cartRepository;
	}

	// Helper method for pagination and sorting
	private Pageable getPageable(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {

		Sort sort = sortOrder.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();

		return PageRequest.of(pageNumber, pageSize, sort);
	}

	// Helper method to convert Page<Product> into ProductResponse
	private ProductResponse getProductResponse(Page<Product> productPage) {

		List<ProductDto> productDtos = productPage.getContent().stream()
				.map(product -> modelMapper.map(product, ProductDto.class)).toList();

		ProductResponse productResponse = new ProductResponse();

		productResponse.setContent(productDtos);
		productResponse.setPageNumber(productPage.getNumber());
		productResponse.setPageSize(productPage.getSize());
		productResponse.setTotalElements(productPage.getTotalElements());
		productResponse.setTotalPages(productPage.getTotalPages());
		productResponse.setLastPage(productPage.isLast());

		return productResponse;
	}

	@Override
	public ProductDto addProduct(ProductDto productDto, Long categoryId) {

		Category category = categoryRepository.findById(categoryId)
				.orElseThrow(() -> new ResourceNotFoundException("Category", "categoryID", categoryId));

		Product product = modelMapper.map(productDto, Product.class);

		product.setImage("default.png");
		product.setCategory(category);

		double specialPrice = product.getPrice() - (product.getDiscount() * 0.01) * product.getPrice();

		product.setSpecialPrice(specialPrice);

		Product savedProduct = productRepository.save(product);

		return modelMapper.map(savedProduct, ProductDto.class);
	}

	@Override
	public ProductResponse getAllProducts(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {

		Pageable pageable = getPageable(pageNumber, pageSize, sortBy, sortOrder);

		Page<Product> productPage = productRepository.findAll(pageable);

		return getProductResponse(productPage);
	}

	@Override
	public ProductResponse searchByCategory(Long categoryId, Integer pageNumber, Integer pageSize, String sortBy,
			String sortOrder) {

		Category category = categoryRepository.findById(categoryId)
				.orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", categoryId));

		Pageable pageable = getPageable(pageNumber, pageSize, sortBy, sortOrder);

		Page<Product> productPage = productRepository.findByCategory(category, pageable);

		return getProductResponse(productPage);
	}

	@Override
	public ProductResponse searchProductByKeyword(String keyword, Integer pageNumber, Integer pageSize, String sortBy,
			String sortOrder) {

		Pageable pageable = getPageable(pageNumber, pageSize, sortBy, sortOrder);

		Page<Product> productPage = productRepository.findByProductNameContainingIgnoreCase(keyword, pageable);

		return getProductResponse(productPage);
	}

	 @Override
	    public ProductDto updateProduct(Long productId, ProductDto productDto) {
	        Product productFromDb = productRepository.findById(productId)
	                .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

	        Product product = modelMapper.map(productDto, Product.class);

	        productFromDb.setProductName(product.getProductName());
	        productFromDb.setDescription(product.getDescription());
	        productFromDb.setQuantity(product.getQuantity());
	        productFromDb.setDiscount(product.getDiscount());
	        productFromDb.setPrice(product.getPrice());
	        productFromDb.setSpecialPrice(product.getSpecialPrice());

	        Product savedProduct = productRepository.save(productFromDb);

	        List<Cart> carts = cartRepository.findCartsByProductId(productId);

	        List<CartDto> cartDTOs = carts.stream().map(cart -> {
	            CartDto cartDTO = modelMapper.map(cart, CartDto.class);

	            List<ProductDto> products = cart.getCartItems().stream()
	                    .map(p -> modelMapper.map(p.getProduct(), ProductDto.class)).collect(Collectors.toList());

	            cartDTO.setProducts(products);

	            return cartDTO;

	        }).collect(Collectors.toList());

	        cartDTOs.forEach(cart -> cartService.updateProductInCarts(cart.getCartId(), productId));

	        return modelMapper.map(savedProduct, ProductDto.class);
	    }

	@Override
	public ProductDto deleteProduct(Long productId) {

		Product product = productRepository.findById(productId)
				.orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

		productRepository.delete(product); 
		return modelMapper.map(product, ProductDto.class);
	}

	@Override
	public ProductDto updateProductImage(Long productId, MultipartFile image) throws IOException {

		Product productFromDb = productRepository.findById(productId)
				.orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

		String fileName = fileService.uploadImage(path, image);

		productFromDb.setImage(fileName);

		Product updatedProduct = productRepository.save(productFromDb);

		return modelMapper.map(updatedProduct, ProductDto.class);
	}
	
	
}
