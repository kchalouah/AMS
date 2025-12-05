package com.sip.ams.services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.sip.ams.entities.Provider;
import com.sip.ams.repositories.ProviderRepository;

@Service
public class ProviderServiceImp implements ProviderService{
	@Autowired
	ProviderRepository providerRepository;
	
	@Value("${file.upload-dir:uploads/providers}")
	private String uploadDir;

	@Override
	public List<Provider> getAllProviders() {
		return (List<Provider>)this.providerRepository.findAll();
		
	}

	@Override
	public Provider saveProvider(Provider provider) {
		return this.providerRepository.save(provider);
	}
	
	@Override
	public Provider saveProviderWithLogo(MultipartFile file, String name, String email, String address) {
		Provider provider = new Provider();
		provider.setName(name);
		provider.setEmail(email);
		provider.setAddress(address);
		
		if (file != null && !file.isEmpty()) {
			try {
				// Create upload directory if it doesn't exist
				Path uploadPath = Paths.get(uploadDir);
				System.out.println("Upload directory: " + uploadPath.toAbsolutePath());
				
				if (!Files.exists(uploadPath)) {
					Files.createDirectories(uploadPath);
					System.out.println("Created upload directory: " + uploadPath.toAbsolutePath());
				}
				
				// Generate unique filename
				String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
				String fileExtension = "";
				int dotIndex = originalFilename.lastIndexOf('.');
				if (dotIndex > 0) {
					fileExtension = originalFilename.substring(dotIndex);
				}
				String uniqueFilename = UUID.randomUUID().toString() + fileExtension;
				
				// Save file
				Path filePath = uploadPath.resolve(uniqueFilename);
				Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
				
				System.out.println("File saved successfully to: " + filePath.toAbsolutePath());
				
				// Set logo filename in provider
				provider.setLogo(uniqueFilename);
				
			} catch (IOException e) {
				System.err.println("Error saving file: " + e.getMessage());
				e.printStackTrace();
				throw new RuntimeException("Failed to store file: " + e.getMessage());
			}
		} else {
			System.out.println("No file provided or file is empty");
		}
		
		return this.providerRepository.save(provider);
	}

	@Override
	public Provider updateProviderLogo(int id, MultipartFile file) {
		Optional<Provider> providerOpt = this.providerRepository.findById(id);
		
		if (providerOpt.isEmpty()) {
			throw new RuntimeException("Provider not found with id: " + id);
		}
		
		Provider provider = providerOpt.get();
		
		// Delete old logo file if exists
		if (provider.getLogo() != null) {
			try {
				Path oldFilePath = Paths.get(uploadDir).resolve(provider.getLogo());
				Files.deleteIfExists(oldFilePath);
			} catch (IOException e) {
				System.err.println("Failed to delete old logo file: " + e.getMessage());
			}
		}
		
		// Upload new logo
		if (file != null && !file.isEmpty()) {
			try {
				// Create upload directory if it doesn't exist
				Path uploadPath = Paths.get(uploadDir);
				if (!Files.exists(uploadPath)) {
					Files.createDirectories(uploadPath);
				}
				
				// Generate unique filename
				String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
				String fileExtension = "";
				int dotIndex = originalFilename.lastIndexOf('.');
				if (dotIndex > 0) {
					fileExtension = originalFilename.substring(dotIndex);
				}
				String uniqueFilename = UUID.randomUUID().toString() + fileExtension;
				
				// Save file
				Path filePath = uploadPath.resolve(uniqueFilename);
				Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
				
				// Update logo filename in provider
				provider.setLogo(uniqueFilename);
				
			} catch (IOException e) {
				throw new RuntimeException("Failed to store file: " + e.getMessage());
			}
		}
		
		return this.providerRepository.save(provider);
	}

	@Override
	public Optional<Provider> getProviderById(int id) {
		return this.providerRepository.findById(id);
	}

	@Override
	public void deleteProviderById(int id) {
		// Delete logo file if exists
		Optional<Provider> providerOpt = this.providerRepository.findById(id);
		if (providerOpt.isPresent() && providerOpt.get().getLogo() != null) {
			try {
				Path filePath = Paths.get(uploadDir).resolve(providerOpt.get().getLogo());
				Files.deleteIfExists(filePath);
			} catch (IOException e) {
				// Log error but continue with deletion
				System.err.println("Failed to delete logo file: " + e.getMessage());
			}
		}
		this.providerRepository.deleteById(id);
	}

}
