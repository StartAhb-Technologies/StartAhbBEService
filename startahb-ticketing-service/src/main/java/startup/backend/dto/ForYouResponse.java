package startup.backend.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ForYouResponse {

    private List<ForYouActivityResponse> activities;

    private List<ForYouActivityResponse> olderActivities;

    private int assignedToMeCount;

    private String selectedFilter;
}