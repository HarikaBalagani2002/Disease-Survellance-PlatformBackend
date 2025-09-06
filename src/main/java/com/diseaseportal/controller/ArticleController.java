package com.diseaseportal.controller;

import com.diseaseportal.entity.Article;
import com.diseaseportal.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/articles")
@CrossOrigin(origins = "*")
public class ArticleController {
    
    @Autowired
    private ArticleService articleService;
    
    // Test endpoint
    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("Article API is working!");
    }
    
    // Create new article
    @PostMapping("/create")
    public ResponseEntity<?> createArticle(@RequestBody Map<String, Object> request) {
        try {
            String title = (String) request.get("title");
            String content = (String) request.get("content");
            String summary = (String) request.get("summary");
            String diseaseName = (String) request.get("diseaseName");
            String sourceUrl = (String) request.get("sourceUrl");
            String sourceName = (String) request.get("sourceName");
            Long authorId = Long.valueOf(request.get("authorId").toString());
            
            Article article = articleService.createArticle(title, content, summary, 
                    diseaseName, sourceUrl, sourceName, authorId);
            
            return ResponseEntity.ok(article);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error creating article: " + e.getMessage());
        }
    }
    
    // Get all published articles
    @GetMapping("/published")
    public ResponseEntity<Page<Article>> getPublishedArticles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Article> articles = articleService.getPublishedArticles(pageable);
        return ResponseEntity.ok(articles);
    }
    
    // Get article by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getArticleById(@PathVariable Long id) {
        Optional<Article> article = articleService.getArticleById(id);
        
        if (article.isPresent()) {
            return ResponseEntity.ok(article.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    // Search articles
    @GetMapping("/search")
    public ResponseEntity<Page<Article>> searchArticles(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String disease,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Article> articles = articleService.searchArticles(query, disease, pageable);
        return ResponseEntity.ok(articles);
    }
    
    // Get articles by disease
    @GetMapping("/disease/{diseaseName}")
    public ResponseEntity<Page<Article>> getArticlesByDisease(
            @PathVariable String diseaseName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Article> articles = articleService.getArticlesByDisease(diseaseName, pageable);
        return ResponseEntity.ok(articles);
    }
    
    // Publish article
    @PutMapping("/{id}/publish")
    public ResponseEntity<?> publishArticle(@PathVariable Long id) {
        try {
            Article article = articleService.publishArticle(id);
            return ResponseEntity.ok(article);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error publishing article: " + e.getMessage());
        }
    }
    
    // Get all articles (admin)
    @GetMapping("/all")
    public ResponseEntity<Page<Article>> getAllArticles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Article> articles = articleService.getAllArticles(pageable);
        return ResponseEntity.ok(articles);
    }
    
    // Analytics - disease statistics
    @GetMapping("/analytics/diseases")
    public ResponseEntity<List<Object[]>> getDiseaseStatistics() {
        List<Object[]> statistics = articleService.getDiseaseStatistics();
        return ResponseEntity.ok(statistics);
    }
    
    // Get top viewed articles
    @GetMapping("/top-viewed")
    public ResponseEntity<List<Article>> getTopViewedArticles() {
        List<Article> articles = articleService.getTopViewedArticles();
        return ResponseEntity.ok(articles);
    }
}
