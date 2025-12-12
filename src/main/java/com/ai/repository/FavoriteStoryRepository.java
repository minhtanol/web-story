//package com.ai.repository;
//
//import com.ai.entity.FavoriteStory;
//import com.ai.entity.Story;
//import com.ai.entity.User;
//import org.springframework.data.jpa.repository.JpaRepository;
//import java.util.List;
//import java.util.Optional;
//
//public interface FavoriteStoryRepository extends JpaRepository<FavoriteStory, Long> {
//
//    List<FavoriteStory> findByUser(User user);
//
//    Optional<FavoriteStory> findByUserAndStory(User user, Story story);
//
//    boolean existsByUserAndStory(User user, Story story);
//
//    Long countByUser(User user);
//
//    Long countByStory(Story story);
//
//    void deleteByUserAndStory(User user, Story story);
//}