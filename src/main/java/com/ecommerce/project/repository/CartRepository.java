package com.ecommerce.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.project.model.Cart;
import com.ecommerce.project.model.User;

public interface CartRepository extends JpaRepository<Cart, Long>{

	//Cart findCartByEmail(String email);
	
	Cart findCartByUser_Email(String email);
	
	//Cart findCartByUser(User user);
}
