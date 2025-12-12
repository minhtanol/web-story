//package com.ai.repository;
//
//import com.ai.entity.SiteVisit;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
//import java.time.LocalDateTime;
//import java.util.List;
//
//public interface SiteVisitRepository extends JpaRepository<SiteVisit, Long> {
//
//    Long countByVisitedAtBetween(LocalDateTime start, LocalDateTime end);
//
//    @Query("SELECT COUNT(DISTINCT v.ipAddress) FROM SiteVisit v WHERE v.visitedAt BETWEEN :start AND :end")
//    Long countDistinctIpAddressByVisitedAtBetween(@Param("start") LocalDateTime start,
//                                                  @Param("end") LocalDateTime end);
//
//    @Query("SELECT COUNT(DISTINCT v.ipAddress) FROM SiteVisit v")
//    Long countDistinctIpAddress();
//
//    @Query(value = "SELECT v.pageVisited, COUNT(v) as count FROM SiteVisit v " +
//            "WHERE v.visitedAt BETWEEN :start AND :end " +
//            "GROUP BY v.pageVisited ORDER BY count DESC LIMIT :limit", nativeQuery = false)
//    List<Object[]> findPopularPages(@Param("start") LocalDateTime start,
//                                    @Param("end") LocalDateTime end,
//                                    @Param("limit") int limit);
//
//    @Query("SELECT DATE(v.visitedAt) as date, COUNT(v) as count FROM SiteVisit v " +
//            "WHERE v.visitedAt BETWEEN :start AND :end " +
//            "GROUP BY DATE(v.visitedAt) ORDER BY date")
//    List<Object[]> getDailyVisits(@Param("start") LocalDateTime start,
//                                  @Param("end") LocalDateTime end);
//
//    @Query("SELECT v FROM SiteVisit v WHERE v.user IS NOT NULL ORDER BY v.visitedAt DESC")
//    List<SiteVisit> findRecentUserVisits();
//}