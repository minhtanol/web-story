//package com.ai.repository;
//
//import com.ai.entity.Story;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
//import org.springframework.stereotype.Repository;
//
//import java.time.LocalDateTime;
//import java.util.List;
//
//@Repository
//public interface StoryRepository extends JpaRepository<Story, Long>, JpaSpecificationExecutor<Story> {
//
//    Page<Story> findByCategory(String category, Pageable pageable);
//
//    Page<Story> findByAuthor(String author, Pageable pageable);
//
//    Page<Story> findByStatus(Story.Status status, Pageable pageable);
//
//    @Query("SELECT s FROM Story s WHERE " +
//            "LOWER(s.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
//            "LOWER(s.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
//            "LOWER(s.author) LIKE LOWER(CONCAT('%', :keyword, '%'))")
//    Page<Story> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
//
//    @Query("SELECT s.category, COUNT(s) FROM Story s GROUP BY s.category ORDER BY COUNT(s) DESC")
//    List<Object[]> findPopularCategories(@Param("limit") int limit);
//
//    @Query("SELECT s FROM Story s ORDER BY s.viewCount DESC")
//    List<Story> findTopStoriesByViews(@Param("limit") int limit);
//
//    @Query("SELECT SUM(s.viewCount) FROM Story s")
//    Long sumTotalViews();
//
//    @Query("SELECT DISTINCT s.category FROM Story s")
//    List<String> findAllCategories();
//
//    @Query("SELECT DISTINCT s.author FROM Story s")
//    List<String> findAllAuthors();
//
//    @Query("SELECT SUM(s.totalChapters) FROM Story s")
//    Long sumTotalChapters();
//
//    List<Story> findTop5ByOrderByViewCountDesc();
//
//    @Query("SELECT COUNT(s) FROM Story s WHERE s.createdAt BETWEEN :start AND :end")
//    Long countByCreatedAtBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
//
//    @Query("SELECT COALESCE(SUM(s.totalChapters), 0) FROM Story s WHERE s.createdAt BETWEEN :start AND :end")
//    Long sumNewChapters(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
//
//    @Query("SELECT s.category, COUNT(s) as count FROM Story s GROUP BY s.category")
//    List<Object[]> findCategoryStatistics();
//
//    @Query("SELECT s FROM Story s WHERE s.totalChapters > 0 ORDER BY s.updatedAt DESC")
//    Page<Story> findRecentlyUpdated(Pageable pageable);
//
//    @Query("SELECT COUNT(s) FROM Story s WHERE s.status = :status")
//    Long countByStatus(@Param("status") Story.Status status);
//}