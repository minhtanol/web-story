package com.ai.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
public class AnalyticsDTO {
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    private Long totalVisits;
    private Long uniqueVisitors;
    private List<Map<String, Object>> popularPages;
    private Long newUsers;
    private Long newStories;
    private Integer newChapters;

    @Data
    public static class VisitStats {
        private String date;
        private Long count;
    }

    @Data
    public static class PopularPage {
        private String page;
        private Long visits;
    }
}
