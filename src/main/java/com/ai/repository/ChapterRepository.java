//package com.ai.repository;
//
//import com.ai.entity.Chapter;
//import com.ai.entity.Story;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
//import java.util.List;
//import java.util.Optional;
//
//public interface ChapterRepository extends JpaRepository<Chapter, Long> {
//
//    List<Chapter> findByStoryOrderByChapterNumberAsc(Story story);
//
//    Optional<Chapter> findByStoryAndChapterNumber(Story story, Integer chapterNumber);
//
//    @Query("SELECT c FROM Chapter c WHERE c.story.id = :storyId ORDER BY c.chapterNumber")
//    List<Chapter> findByStoryId(@Param("storyId") Long storyId);
//
//    @Query("SELECT MAX(c.chapterNumber) FROM Chapter c WHERE c.story = :story")
//    Optional<Integer> findMaxChapterNumberByStory(@Param("story") Story story);
//
//    void deleteByStory(Story story);
//
//    @Query("SELECT COUNT(c) FROM Chapter c WHERE c.story = :story")
//    Long countByStory(@Param("story") Story story);
//}
