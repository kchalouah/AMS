package com.sip.ams.controllers;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.sip.ams.entities.Provider;
import com.sip.ams.services.ProviderService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/providers")
public class ProviderController {
	@Autowired
	ProviderService providerService;
	
	
	@GetMapping("/")
	@Operation(summary = "Récupération de tous les providers")
	@ApiResponses(
			value = { 
			@ApiResponse(responseCode = "200", description = "Succès de get All Providers"),
			@ApiResponse(responseCode = "500", description = "Problème lors de la récupération") })
	
	
	
	public ResponseEntity<List<Provider>> getAllProviders() {
		return new ResponseEntity<>(this.providerService.getAllProviders(), HttpStatus.OK);
	}
	
	
	
	@PostMapping("/")
	@Operation(summary = "Ajout d'un nouvel provider")
	@ApiResponses(value = { 
			@ApiResponse(responseCode = "201", description = "Insertion avec succès"),
			@ApiResponse(responseCode = "500", description = "Problème lors de l'insertion") })
	
	
	public ResponseEntity<Provider> saveProvider(@RequestBody Provider p) {
		return new ResponseEntity<>(this.providerService.saveProvider(p), HttpStatus.CREATED);
	}
	
	@PostMapping("/upload")
	@Operation(summary = "Ajout d'un provider avec logo")
	@ApiResponses(value = { 
			@ApiResponse(responseCode = "201", description = "Provider créé avec succès"),
			@ApiResponse(responseCode = "500", description = "Problème lors de l'upload") })
	public ResponseEntity<Provider> uploadProvider(
			@RequestParam(value = "file", required = false) MultipartFile file,
			@RequestParam("name") String name,
			@RequestParam("email") String email,
			@RequestParam("address") String address) {
		try {
			Provider provider = this.providerService.saveProviderWithLogo(file, name, email, address);
			return new ResponseEntity<>(provider, HttpStatus.CREATED);
		} catch (Exception e) {
			return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	@PutMapping("/{id}/logo")
	@Operation(summary = "Mise à jour du logo d'un provider")
	@ApiResponses(value = { 
			@ApiResponse(responseCode = "200", description = "Logo mis à jour avec succès"),
			@ApiResponse(responseCode = "404", description = "Provider non trouvé"),
			@ApiResponse(responseCode = "500", description = "Problème lors de la mise à jour") })
	public ResponseEntity<Provider> updateProviderLogo(
			@PathVariable int id,
			@RequestParam("file") MultipartFile file) {
		try {
			Provider provider = this.providerService.updateProviderLogo(id, file);
			return new ResponseEntity<>(provider, HttpStatus.OK);
		} catch (RuntimeException e) {
			if (e.getMessage().contains("not found")) {
				return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
			}
			return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	@Operation(summary = "Recherche d'un provider par son id")
	@ApiResponses(value = { 
			
			@ApiResponse(responseCode = "200", description = "Si provider est trouvé"),
			@ApiResponse(responseCode = "404", description = "Provider inexistant") })
	
	
	@GetMapping("/{id}")
	public ResponseEntity<Provider> getProviderById(@PathVariable int id) {
		
	 Optional<Provider> opt = this.providerService.getProviderById(id);

		if (opt.isEmpty())
			return ResponseEntity.notFound().build();
		else
			return new ResponseEntity<>(opt.get(), HttpStatus.OK); // code 200
	}
	
	@Operation(summary = "Suppression d'un provider par son id")
	@ApiResponses(value = { @ApiResponse(responseCode = "204", description = "Si provider est trouvé puis supprimé"),
			@ApiResponse(responseCode = "404", description = "Provider inexistant") })
	@DeleteMapping("/{id}")
	public ResponseEntity<Provider> deleteProviderById(@PathVariable int id){
		
		Optional<Provider> opt = this.providerService.getProviderById(id);
		
		if (opt.isEmpty())
			return ResponseEntity.notFound().build();  // code 404
		else {
			this.providerService.deleteProviderById(id);
			return ResponseEntity.noContent().build();  // code 204
		}
	}

}
