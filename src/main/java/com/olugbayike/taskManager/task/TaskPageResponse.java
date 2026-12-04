package com.olugbayike.taskManager.task;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Paginated response for tasks")
public class TaskPageResponse {

    @Schema(description = "List of tasks")
    private List<TaskResponseDto> content;

    @Schema(description = "Current page number (0-based)")
    private int pageNumber;

    @Schema(description = "Number of items per page")
    private int pageSize;

    @Schema(description = "Total number of elements")
    private long totalElements;

    @Schema(description = "Total number of pages")
    private int totalPages;

    @Schema(description = "Is this the last page?")
    private boolean last;

    // getters and setters
}

