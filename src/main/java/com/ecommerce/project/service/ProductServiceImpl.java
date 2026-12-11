package com.ecommerce.project.service;
import java.io.IOException;
import java.util.List;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.ecommerce.project.exception.ResourceNotFoundException;
import com.ecommerce.project.model.Category;
import com.ecommerce.project.model.Product;
import com.ecommerce.project.payload.ProductDto;
import com.ecommerce.project.payload.ProductResponse;
import com.ecommerce.project.repository.CategoryRepository;
import com.ecommerce.project.repository.ProductRepository;


@Service
public class ProductServiceImpl implements ProductService {

	private final CategoryRepository categoryRepository;

	private final ProductRepository productRepository;

	private final ModelMapper modelMapper;
	
	private final  FileService fileService;
	
	@Value("${project.image}")
	private String path;

	ProductServiceImpl(CategoryRepository categoryRepository, ModelMapper modelMapper, ProductRepository productRepository, FileService fileService) {
		this.categoryRepository = categoryRepository;
		this.modelMapper = modelMapper;
		this.productRepository = productRepository;
		this.fileService = fileService;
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
	public ProductResponse getAllProducts() {

		List<Product> products = productRepository.findAll();
		List<ProductDto> listDto = products.stream().map(product -> modelMapper.map(product, ProductDto.class))
				.toList();

		ProductResponse productResponse = new ProductResponse();
		productResponse.setContent(listDto);
		return productResponse;
	}

	@Override
	public ProductResponse searchByCategory(Long categoryId) {

		Category category = categoryRepository.findById(categoryId)
				.orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", categoryId));

		List<Product> response = productRepository.findByCategoryOrderByPriceAsc(category);

		List<ProductDto> responseDto = response.stream().map(product -> modelMapper.map(product, ProductDto.class))
				.toList();

		ProductResponse productResponse = new ProductResponse();

		productResponse.setContent(responseDto);

		return productResponse;
	}

	@Override
	public ProductResponse searchProductByKeyword(String keyword) {

		List<Product> products = productRepository.findByProductNameContainingIgnoreCase(keyword);

		List<ProductDto> productDto = products.stream().map(product -> modelMapper.map(product, ProductDto.class))
				.toList();

		ProductResponse productResponse = new ProductResponse();

		productResponse.setContent(productDto);

		return productResponse;
	}

	@Override
	public ProductDto updateProduct(ProductDto productDto, Long productId) {

		Product productFromDb = productRepository.findById(productId)
				.orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

		Product product = modelMapper.map(productFromDb, Product.class);
		productFromDb.setProductName(product.getProductName());
		productFromDb.setDescription(product.getDescription());
		productFromDb.setQuantity(product.getQuantity());
		productFromDb.setPrice(product.getPrice());
		productFromDb.setSpecialPrice(product.getSpecialPrice());

		Product savedProduct = productRepository.save(productFromDb);
		ProductDto savedProductDto = modelMapper.map(savedProduct, ProductDto.class);

		return savedProductDto;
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

		

		String fileName = fileService. uploadImage(path, image);

		// Store uploaded image filename in Product entity
		productFromDb.setImage(fileName);

		Product updatedProduct = productRepository.save(productFromDb);

		return modelMapper.map(updatedProduct, ProductDto.class);
	}

	

}
