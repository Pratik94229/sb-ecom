package com.ecommerce.project.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name="addresses")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Address {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long addressId;
	
	@NotBlank
	@Size(min=5,message = "Street name must be atleast 5 character")
	private String street;
	
	@NotBlank
	@Size(min=5,message = "Building name must be atleast 5 character")
	private String buildingName;
	
	@NotBlank
	@Size(min=5,message = "City name must be atleast 5 character")
	private String city;
	
	@NotBlank
	@Size(min=2,message = "City name must be atleast 2 character")
	private String state;
	
	@NotBlank
	@Size(min=2,message = "Country name must be atleast 2 character")
	private String country;
	
	@NotBlank
	@Size(min=6,message = "Pincode must be atleast 6 numbers")
	private String pincode;
	
	@ToString.Exclude
	@ManyToMany(mappedBy = "addresses")
	private List<User> users = new ArrayList<User>();


	public Address(@NotBlank @Size(min = 5, message = "Street name must be atleast 5 character") String street,
			@NotBlank @Size(min = 5, message = "Building name must be atleast 5 character") String buildingName,
			@NotBlank @Size(min = 5, message = "City name must be atleast 5 character") String city,
			@NotBlank @Size(min = 2, message = "City name must be atleast 2 character") String state,
			@NotBlank @Size(min = 2, message = "Country name must be atleast 2 character") String country,
			@NotBlank @Size(min = 6, message = "Pincode must be atleast 6 numbers") String pincode) {
		super();
		this.street = street;
		this.buildingName = buildingName;
		this.city = city;
		this.state = state;
		this.country = country;
		this.pincode = pincode;
	}
	
    
}
