package com.diseaseportal.repository;

import com.diseaseportal.entity.Article;
import com.diseaseportal.entity.ArticleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {
    
    // Find articles by disease name
    Page<Article> findByDiseaseNameContainingIgnoreCase(String diseaseName, Pageable pageable);
    
    // Find articles by status
    Page<Article> findByStatus(ArticleStatus status, Pageable pageable);
    
    // Find articles by author
    Page<Article> findByAuthor_UserId(Long authorId, Pageable pageable);
    
    // Search articles by title or content
    @Query("SELECT a FROM Article a WHERE " +
           "(LOWER(a.title) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(a.content) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "a.status = :status")
    Page<Article> searchArticles(@Param("search") String search, 
                                @Param("status") ArticleStatus status, 
                                Pageable pageable);
    
    // Get published articles only
    Page<Article> findByStatusOrderByCreatedAtDesc(ArticleStatus status, Pageable pageable);
    
    // Count articles by disease for analytics
    @Query("SELECT a.diseaseName, COUNT(a) FROM Article a WHERE a.status = 'PUBLISHED' GROUP BY a.diseaseName")
    List<Object[]> countArticlesByDisease();
    
    // Get top viewed articles
    List<Article> findTop10ByStatusOrderByViewCountDesc(ArticleStatus status);
    
    // Custom query for complex filtering
    @Query("SELECT a FROM Article a WHERE " +
           "(:diseaseName IS NULL OR LOWER(a.diseaseName) LIKE LOWER(CONCAT('%', :diseaseName, '%'))) AND " +
           "(:search IS NULL OR LOWER(a.title) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(a.content) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "a.status = :status")
    Page<Article> findArticlesWithFilters(@Param("diseaseName") String diseaseName,
                                         @Param("search") String search,
                                         @Param("status") ArticleStatus status,
                                         Pageable pageable);
}
