//package com.ai.repository;
//
//import com.ai.entity.ReadingHistory;
//import com.ai.entity.Story;
//import com.ai.entity.User;
//import org.springframework.data.jpa.repository.JpaRepository;
//import java.util.List;
//import java.util.Optional;
//
//public interface ReadingHistoryRepository extends JpaRepository<ReadingHistory, Long> {
//
//    List<ReadingHistory> findByUserOrderByReadAtDesc(User user);
//
//    Optional<ReadingHistory> findByUserAndStory(User user, Story story);
//
//    List<ReadingHistory> findByUserAndStoryOrderByReadAtDesc(User user, Story story);
//
//    Long countByUser(User user);
//
//    Long countByStory(Story story);
//
//    void deleteByUserAndStory(User user, Story story);
//}
