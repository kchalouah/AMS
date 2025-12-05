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

import com.sip.ams.dto.ArticleDTO;
import com.sip.ams.entities.Article;
import com.sip.ams.entities.Provider;
import com.sip.ams.repositories.ArticleRepository;
import com.sip.ams.repositories.ProviderRepository;

@Service
public class ArticleServiceImpl implements ArticleService{

	@Autowired
	ArticleRepository articleRepository;
	
	@Autowired
	ProviderRepository providerRepository;
	
	@Value("${file.upload-dir-articles:uploads/articles}")
	private String uploadDir;
	
	@Override
	public List<Article> getAllArticles() {
		// TODO Auto-generated method stub
		return (List<Article>)this.articleRepository.findAll();
	}

	@Override
	public Article saveArticle(Article article) {
		// TODO Auto-generated method stub
		return this.articleRepository.save(article);
	}

	@Override
	public Optional<Article> getArticleById(int id) {
		// TODO Auto-generated method stub
		return this.articleRepository.findById(id);
	}

	@Override
	public Article saveArticleWithImage(MultipartFile file, String libelle, double price, int providerId) {
		Optional<Provider> providerOpt = this.providerRepository.findById(providerId);
		if (providerOpt.isEmpty()) {
			throw new RuntimeException("Provider not found with id: " + providerId);
		}
		
		Article article = new Article();
		article.setLibelle(libelle);
		article.setPrice(price);
		article.setProvider(providerOpt.get());
		
		if (file != null && !file.isEmpty()) {
			try {
				Path uploadPath = Paths.get(uploadDir);
				if (!Files.exists(uploadPath)) {
					Files.createDirectories(uploadPath);
				}
				
				String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
				String fileExtension = "";
				int dotIndex = originalFilename.lastIndexOf('.');
				if (dotIndex > 0) {
					fileExtension = originalFilename.substring(dotIndex);
				}
				String uniqueFilename = UUID.randomUUID().toString() + fileExtension;
				
				Path filePath = uploadPath.resolve(uniqueFilename);
				Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
				
				article.setImage(uniqueFilename);
				
			} catch (IOException e) {
				throw new RuntimeException("Failed to store file: " + e.getMessage());
			}
		}
		
		return this.articleRepository.save(article);
	}
	
	@Override
	public Article updateArticleImage(int id, MultipartFile file) {
		Optional<Article> articleOpt = this.articleRepository.findById(id);
		
		if (articleOpt.isEmpty()) {
			throw new RuntimeException("Article not found with id: " + id);
		}
		
		Article article = articleOpt.get();
		
		if (article.getImage() != null) {
			try {
				Path oldFilePath = Paths.get(uploadDir).resolve(article.getImage());
				Files.deleteIfExists(oldFilePath);
			} catch (IOException e) {
				System.err.println("Failed to delete old image file: " + e.getMessage());
			}
		}
		
		if (file != null && !file.isEmpty()) {
			try {
				Path uploadPath = Paths.get(uploadDir);
				if (!Files.exists(uploadPath)) {
					Files.createDirectories(uploadPath);
				}
				
				String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
				String fileExtension = "";
				int dotIndex = originalFilename.lastIndexOf('.');
				if (dotIndex > 0) {
					fileExtension = originalFilename.substring(dotIndex);
				}
				String uniqueFilename = UUID.randomUUID().toString() + fileExtension;
				
				Path filePath = uploadPath.resolve(uniqueFilename);
				Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
				
				article.setImage(uniqueFilename);
				
			} catch (IOException e) {
				throw new RuntimeException("Failed to store file: " + e.getMessage());
			}
		}
		
		return this.articleRepository.save(article);
	}
	
	@Override
	public void deleteArticleById(int id) {
		Optional<Article> articleOpt = this.articleRepository.findById(id);
		if (articleOpt.isPresent() && articleOpt.get().getImage() != null) {
			try {
				Path filePath = Paths.get(uploadDir).resolve(articleOpt.get().getImage());
				Files.deleteIfExists(filePath);
			} catch (IOException e) {
				System.err.println("Failed to delete image file: " + e.getMessage());
			}
		}
		this.articleRepository.deleteById(id);
	}

	@Override
	public Article updateArticle(ArticleDTO articleModel) {
		//int idArticle = articleModel.getId();
		Optional<Article> optArticle =  this.articleRepository.findById(articleModel.getId());
		
		Optional<Provider> optProvider = this.providerRepository.findById(articleModel.getIdProvider());
		
		    Article article = optArticle.get();
		    Provider provider = optProvider.get();
		    
		    article.setLibelle(articleModel.getLibelle());
		    article.setPrice(articleModel.getPrice());
		    article.setProvider(provider);
			return article;
		}
	

}