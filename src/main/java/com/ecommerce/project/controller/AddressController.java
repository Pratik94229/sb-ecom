package com.ecommerce.project.controller;

import com.ecommerce.project.service.AddressServiceImpl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.project.model.User;
import com.ecommerce.project.payload.AddressDto;
import com.ecommerce.project.service.AddressService;
import com.ecommerce.project.util.AuthUtil;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class AddressController {

	private final AddressServiceImpl addressServiceImpl;

	final AddressService addressService;

	final AuthUtil authUtil;

	AddressController(AddressService addressService, AuthUtil authUtil, AddressServiceImpl addressServiceImpl) {
		this.addressService = addressService;
		this.authUtil = authUtil;
		this.addressServiceImpl = addressServiceImpl;
	}

	@PostMapping("/addresses")
	public ResponseEntity<AddressDto> createAddress(@RequestBody @Valid AddressDto addressDto) {
		User loggedInUser = authUtil.loggedInUser();

		AddressDto address = addressService.createAddress(addressDto, loggedInUser);
		return ResponseEntity.status(HttpStatus.CREATED).body(address);

	}

	@PutMapping("/addresses/update")
	public ResponseEntity<AddressDto> updateAddress(@RequestBody @Valid AddressDto addressDto) {

		User loggedInUser = authUtil.loggedInUser();

		AddressDto updatedAddress = addressService.updateAddress(addressDto, loggedInUser);

		return ResponseEntity.status(HttpStatus.ACCEPTED).body(updatedAddress);

	}

	@GetMapping("/addresses")
	public ResponseEntity<List<AddressDto>> getAddresses() {

		List<AddressDto> addresses = addressService.getAddresses();
		return ResponseEntity.status(HttpStatus.ACCEPTED).body(addresses);

	}

	@GetMapping("/addresses/{addressId}")
	public ResponseEntity<AddressDto> getAddressById(@PathVariable Long addressId) {

		AddressDto address = addressService.getAddressById(addressId);
		return ResponseEntity.status(HttpStatus.ACCEPTED).body(address);

	}

	@DeleteMapping("/addresses/{addressId}")
	public ResponseEntity<String> deleteAddress(@PathVariable Long addressId) {
		String status = addressService.deleteAddress(addressId);
		return new ResponseEntity<>(status, HttpStatus.OK);
	}

	@GetMapping("/users/addresses")
	public ResponseEntity<List<AddressDto>> getUserAddresses() {

		User loggedInUser = authUtil.loggedInUser();
		List<AddressDto> userAddresses = addressService.getUserAddresses(loggedInUser);
		return ResponseEntity.status(HttpStatus.ACCEPTED).body(userAddresses);

	}
	
	@PutMapping("/addresses/{addressId}")
	public ResponseEntity<AddressDto> updateAddressById(@RequestBody @Valid AddressDto addressDto,
			@PathVariable Long addressId) {

		User loggedInUser = authUtil.loggedInUser();

		AddressDto updatedAddress = addressService.updateAddress(addressDto, addressId);

		return ResponseEntity.status(HttpStatus.ACCEPTED).body(updatedAddress);

	}
}
