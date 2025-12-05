package com.sip.ams.services;

import java.util.List;
import java.util.Optional;

import org.springframework.web.multipart.MultipartFile;

import com.sip.ams.dto.ArticleDTO;
import com.sip.ams.entities.Article;

public interface ArticleService {  // CRUD
	public List<Article> getAllArticles(); // select R(Read)
	public Article saveArticle(Article article); // insert ou bien update C(Create|Update)
	public Article saveArticleWithImage(MultipartFile file, String libelle, double price, int providerId);
	public Article updateArticleImage(int id, MultipartFile file);
	public Optional<Article> getArticleById(int id);  //Select
	public void deleteArticleById(int id);  // Delete
	public Article updateArticle(ArticleDTO articleModel); // update d'un article

}
