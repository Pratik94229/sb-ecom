package com.ecommerce.project.payload;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor 
public class CartItemsDto {

	private Long cartItemId;
	private CartDto cart;
	private  ProductDto productDto;
	private Integer quantity;
	private Double discount;
	private Double productPrice;

}
