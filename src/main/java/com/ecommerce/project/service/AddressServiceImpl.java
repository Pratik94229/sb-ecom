package com.ecommerce.project.service;

import java.util.List;
import java.util.Optional;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.project.exception.ApiException;
import com.ecommerce.project.exception.ResourceNotFoundException;
import com.ecommerce.project.model.Address;
import com.ecommerce.project.model.User;
import com.ecommerce.project.payload.AddressDto;
import com.ecommerce.project.payload.ApiResponse;
import com.ecommerce.project.repository.AddressRepository;
import com.ecommerce.project.repository.UserRepository;

import jakarta.validation.Valid;

@Service
public class AddressServiceImpl implements AddressService {

	final AddressRepository addressRepository;
	final ModelMapper modelMapper;
	final UserRepository userRepository;

	AddressServiceImpl(AddressRepository addressRepository, ModelMapper modelMapper, UserRepository userRepository) {
		this.addressRepository = addressRepository;
		this.modelMapper = modelMapper;
		this.userRepository = userRepository;
	}

	@Override
	public AddressDto createAddress(AddressDto addressDto, User user) {
		Address address = modelMapper.map(addressDto, Address.class);
		List<Address> addressList = user.getAddresses();
		addressList.add(address);
		user.setAddresses(addressList);
		address.setUser(user);
		Address savedAddress = addressRepository.save(address);
		return modelMapper.map(savedAddress, AddressDto.class);
	}

	@Override
	public AddressDto updateAddress(@Valid AddressDto addressDto, User loggedInUser) {
		Address address = modelMapper.map(addressDto, Address.class);
		List<Address> addressList = loggedInUser.getAddresses();
		addressList.add(address);
		loggedInUser.setAddresses(addressList);
		address.setUser(loggedInUser);
		Address savedAddress = addressRepository.save(address);
		return modelMapper.map(savedAddress, AddressDto.class);
	}
	
	@Override
    public String deleteAddress(Long addressId) {
        Address addressFromDatabase = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", "addressId", addressId));

        User user = addressFromDatabase.getUser();
        user.getAddresses().removeIf(address -> address.getAddressId().equals(addressId));
        userRepository.save(user);

        addressRepository.delete(addressFromDatabase);

        return "Address deleted successfully with addressId: " + addressId;
    }

	@Override
	public List<AddressDto> getAddresses() {
		List<Address> addresses = addressRepository.findAll();
		List<AddressDto> addressDto = addresses.stream()
		         .map(address->modelMapper.map(address, AddressDto.class))
		         .toList();
		return addressDto;
	}

	@Override
	public AddressDto getAddressById(Long addressId) {
		Address addressById = addressRepository.findById(addressId)
				                               .orElseThrow(() -> new ResourceNotFoundException("Address","AddressId", addressId));
		
		return modelMapper.map(addressById, AddressDto.class);
	}

	@Override
	public List<AddressDto> getUserAddresses(User loggedInUser) {
		List<Address> addresses = loggedInUser.getAddresses();
		return addresses.stream().map(address->modelMapper.map(address, AddressDto.class)).toList();
	}


	 @Override
	    public AddressDto updateAddress(AddressDto addressDto,Long addressId) {
	        Address addressFromDatabase = addressRepository.findById(addressId)
	                .orElseThrow(() -> new ResourceNotFoundException("Address", "addressId", addressId));

	        addressFromDatabase.setCity(addressDto.getCity());
	        addressFromDatabase.setPincode(addressDto.getPincode());
	        addressFromDatabase.setState(addressDto.getState());
	        addressFromDatabase.setCountry(addressDto.getCountry());
	        addressFromDatabase.setStreet(addressDto.getStreet());
	        addressFromDatabase.setBuildingName(addressDto.getBuildingName());

	        Address updatedAddress = addressRepository.save(addressFromDatabase);

	        User user = addressFromDatabase.getUser();
	        user.getAddresses().removeIf(address -> address.getAddressId().equals(addressId));
	        user.getAddresses().add(updatedAddress);
	        userRepository.save(user);

	        return modelMapper.map(updatedAddress, AddressDto.class);
	    }
}
