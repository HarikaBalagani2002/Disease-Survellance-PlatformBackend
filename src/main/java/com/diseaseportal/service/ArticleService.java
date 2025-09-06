package com.diseaseportal.service;

import com.diseaseportal.entity.Article;
import com.diseaseportal.entity.ArticleStatus;
import com.diseaseportal.entity.User;
import com.diseaseportal.repository.ArticleRepository;
import com.diseaseportal.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ArticleService {
    
    @Autowired
    private ArticleRepository articleRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    // Create new article
    public Article createArticle(String title, String content, String summary, 
                               String diseaseName, String sourceUrl, String sourceName, 
                               Long authorId) {
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new RuntimeException("Author not found with id: " + authorId));
        
        Article article = new Article();
        article.setTitle(title);
        article.setContent(content);
        article.setSummary(summary);
        article.setDiseaseName(diseaseName);
        article.setSourceUrl(sourceUrl);
        article.setSourceName(sourceName);
        article.setAuthor(author);
        article.setPublicationDate(LocalDate.now());
        article.setStatus(ArticleStatus.DRAFT); // Default to draft
        
        return articleRepository.save(article);
    }
    
    // Get all published articles with pagination
    public Page<Article> getPublishedArticles(Pageable pageable) {
        return articleRepository.findByStatusOrderByCreatedAtDesc(ArticleStatus.PUBLISHED, pageable);
    }
    
    // Get article by ID and increment view count
    public Optional<Article> getArticleById(Long articleId) {
        Optional<Article> article = articleRepository.findById(articleId);
        
        if (article.isPresent()) {
            Article foundArticle = article.get();
            foundArticle.setViewCount(foundArticle.getViewCount() + 1);
            articleRepository.save(foundArticle);
        }
        
        return article;
    }
    
    // Search articles
    public Page<Article> searchArticles(String search, String diseaseName, Pageable pageable) {
        if (search != null || diseaseName != null) {
            return articleRepository.findArticlesWithFilters(diseaseName, search, ArticleStatus.PUBLISHED, pageable);
        } else {
            return getPublishedArticles(pageable);
        }
    }
    
    // Get articles by disease
    public Page<Article> getArticlesByDisease(String diseaseName, Pageable pageable) {
        return articleRepository.findByDiseaseNameContainingIgnoreCase(diseaseName, pageable);
    }
    
    // Get articles by author
    public Page<Article> getArticlesByAuthor(Long authorId, Pageable pageable) {
        return articleRepository.findByAuthor_UserId(authorId, pageable);
    }
    
    // Update article
    public Article updateArticle(Long articleId, String title, String content, String summary,
                               String diseaseName, String sourceUrl, String sourceName) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("Article not found with id: " + articleId));
        
        article.setTitle(title);
        article.setContent(content);
        article.setSummary(summary);
        article.setDiseaseName(diseaseName);
        article.setSourceUrl(sourceUrl);
        article.setSourceName(sourceName);
        
        return articleRepository.save(article);
    }
    
    // Publish article (change status)
    public Article publishArticle(Long articleId) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("Article not found with id: " + articleId));
        
        article.setStatus(ArticleStatus.PUBLISHED);
        return articleRepository.save(article);
    }
    
    // Archive article
    public Article archiveArticle(Long articleId) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("Article not found with id: " + articleId));
        
        article.setStatus(ArticleStatus.ARCHIVED);
        return articleRepository.save(article);
    }
    
    // Delete article
    public void deleteArticle(Long articleId) {
        if (!articleRepository.existsById(articleId)) {
            throw new RuntimeException("Article not found with id: " + articleId);
        }
        articleRepository.deleteById(articleId);
    }
    
    // Get all articles (for admin)
    public Page<Article> getAllArticles(Pageable pageable) {
        return articleRepository.findAll(pageable);
    }
    
    // Analytics - get disease statistics
    public List<Object[]> getDiseaseStatistics() {
        return articleRepository.countArticlesByDisease();
    }
    
    // Get top viewed articles
    public List<Article> getTopViewedArticles() {
        return articleRepository.findTop10ByStatusOrderByViewCountDesc(ArticleStatus.PUBLISHED);
    }
}
