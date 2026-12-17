package com.quicktix.platform.catalogue.service;

import java.util.List;

import com.quicktix.platform.catalogue.dto.CityResponseDTO;
import com.quicktix.platform.catalogue.dto.CreateCityRequest;

public interface CityService {

	List<CityResponseDTO> getAllCities();

	CityResponseDTO getCityById(Integer id);

	CityResponseDTO createCity(CreateCityRequest request);

	CityResponseDTO updateCity(Integer id, CreateCityRequest request);

	void deactivateCity(Integer id);
}
