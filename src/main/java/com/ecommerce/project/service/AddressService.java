package com.ecommerce.project.service;

import java.util.List;

import com.ecommerce.project.model.User;
import com.ecommerce.project.payload.AddressDto;

import jakarta.validation.Valid;

public interface AddressService {

	AddressDto createAddress(AddressDto addressDto,User user);

	AddressDto updateAddress(@Valid AddressDto addressDto, User loggedInUser);

	String deleteAddress(Long addressId);

	List<AddressDto> getAddresses();

	AddressDto getAddressById(Long addressId);

	List<AddressDto> getUserAddresses(User loggedInUser);

	AddressDto updateAddress(@Valid AddressDto addressDto, Long addressId);
	

	
}
