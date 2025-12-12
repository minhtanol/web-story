package com.ai.service;

import com.ai.dto.ChapterCreateDTO;
import com.ai.dto.ChapterDTO;
import com.ai.dto.StoryCreateDTO;
import com.ai.dto.StoryDTO;
import com.ai.dto.StoryUpdateDTO;
import com.ai.entity.Chapter;
import com.ai.entity.Story;
import com.ai.exception.ResourceNotFoundException;
import com.ai.repository.ChapterRepository;
import com.ai.repository.QdrantStoryRepository;
import com.ai.util.DTOConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StoryService {

    private final QdrantStoryRepository storyRepository;
    private final ChapterRepository chapterRepository;
    private final DTOConverter dtoConverter;
    private final FileStorageService fileStorageService;

    public Page<StoryDTO> getAllStories(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("asc") ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        return storyRepository.findAll(pageable)
                .map(dtoConverter::toStoryDTO);
    }

    public StoryDTO getStoryById(Long id) {
        Story story = storyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Story not found with id: " + id));

        story.setViewCount(story.getViewCount() + 1);
        storyRepository.save(story);

        return dtoConverter.toStoryDTO(story);
    }

    public List<ChapterDTO> getStoryChapters(Long storyId) {
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new ResourceNotFoundException("Story not found"));

        return chapterRepository.findByStoryOrderByChapterNumberAsc(story)
                .stream()
                .map(dtoConverter::toChapterDTO)
                .collect(Collectors.toList());
    }

    public ChapterDTO getChapter(Long storyId, Integer chapterNumber) {
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new ResourceNotFoundException("Story not found"));

        Chapter chapter = chapterRepository.findByStoryAndChapterNumber(story, chapterNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Chapter not found"));

        chapter.setViewCount(chapter.getViewCount() + 1);
        chapterRepository.save(chapter);

        return dtoConverter.toChapterDTO(chapter);
    }

    @Transactional
    public StoryDTO createStory(StoryCreateDTO storyDTO, MultipartFile coverImage) {
        Story story = new Story();
        story.setTitle(storyDTO.getTitle());
        story.setDescription(storyDTO.getDescription());
        story.setAuthor(storyDTO.getAuthor());
        story.setCategory(storyDTO.getCategory());
        story.setStatus(Story.Status.valueOf(storyDTO.getStatus()));
        story.setCreatedAt(LocalDateTime.now());
        story.setUpdatedAt(LocalDateTime.now());
        story.setViewCount(0L);
        story.setTotalChapters(0);

        if (coverImage != null && !coverImage.isEmpty()) {
            try {
                String coverImageUrl = fileStorageService.storeCoverImage(coverImage);
                story.setCoverImage(coverImageUrl);
            } catch (Exception e) {
                log.error("Failed to store cover image", e);
            }
        }

        Story savedStory = storyRepository.save(story);
        return dtoConverter.toStoryDTO(savedStory);
    }

    @Transactional
    public ChapterDTO addChapter(Long storyId, ChapterCreateDTO chapterDTO) {
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new ResourceNotFoundException("Story not found"));

        Chapter chapter = new Chapter();
        chapter.setStory(story);
        chapter.setTitle(chapterDTO.getTitle());
        chapter.setContent(chapterDTO.getContent());
        chapter.setChapterNumber(chapterDTO.getChapterNumber());
        chapter.setViewCount(0L);
        chapter.setCreatedAt(LocalDateTime.now());

        Chapter savedChapter = chapterRepository.save(chapter);

        story.setTotalChapters(story.getTotalChapters() + 1);
        story.setUpdatedAt(LocalDateTime.now());
        storyRepository.save(story);

        return dtoConverter.toChapterDTO(savedChapter);
    }

    @Transactional
    public StoryDTO updateStory(Long id, StoryUpdateDTO storyDTO, MultipartFile coverImage) {
        Story story = storyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Story not found"));

        if (storyDTO.getTitle() != null) {
            story.setTitle(storyDTO.getTitle());
        }
        if (storyDTO.getDescription() != null) {
            story.setDescription(storyDTO.getDescription());
        }
        if (storyDTO.getAuthor() != null) {
            story.setAuthor(storyDTO.getAuthor());
        }
        if (storyDTO.getCategory() != null) {
            story.setCategory(storyDTO.getCategory());
        }
        if (storyDTO.getStatus() != null) {
            story.setStatus(Story.Status.valueOf(storyDTO.getStatus()));
        }

        if (coverImage != null && !coverImage.isEmpty()) {
            try {
                String coverImageUrl = fileStorageService.storeCoverImage(coverImage);
                story.setCoverImage(coverImageUrl);
            } catch (Exception e) {
                log.error("Failed to store cover image", e);
            }
        }

        story.setUpdatedAt(LocalDateTime.now());
        Story updatedStory = storyRepository.save(story);

        return dtoConverter.toStoryDTO(updatedStory);
    }

    @Transactional
    public void deleteStory(Long id) {
        Story story = storyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Story not found"));

        chapterRepository.deleteByStory(story);
        storyRepository.delete(story);
    }

    public Object getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalStories", storyRepository.count());
        stats.put("totalChapters", storyRepository.sumTotalChapters());
        stats.put("totalViews", storyRepository.sumTotalViews());
        stats.put("ongoingStories", storyRepository.countByStatus(Story.Status.ONGOING));
        stats.put("completedStories", storyRepository.countByStatus(Story.Status.COMPLETED));

        return stats;
    }

    public List<Story> getAllStories() {
        return storyRepository.findAll();
    }

    public Story getStoryByIdEntity(Long id) {
        return storyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Story not found"));
    }

    public Page<Story> searchStories(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return storyRepository.searchByKeyword(query, pageable);
    }

    public void generateAndStoreEmbedding(Story story) {
        log.info("Generating embedding for story: {}", story.getId());
        // Implementation depends on your embedding service
    }
}