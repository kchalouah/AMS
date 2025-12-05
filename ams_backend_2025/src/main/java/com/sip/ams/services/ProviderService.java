package com.sip.ams.services;

import java.util.List;
import java.util.Optional;

import org.springframework.web.multipart.MultipartFile;

import com.sip.ams.entities.Provider;

public interface ProviderService {

	public List<Provider> getAllProviders();
	public Provider saveProvider(Provider provider);
	public Provider saveProviderWithLogo(MultipartFile file, String name, String email, String address);
	public Provider updateProviderLogo(int id, MultipartFile file);
	public Optional<Provider> getProviderById(int id);
	public void deleteProviderById(int id);
}