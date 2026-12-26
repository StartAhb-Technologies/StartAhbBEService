package com.example.startahb_chat_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * creatorId is NEVER accepted from the client - it's the authenticated user
 * (resolved in ChatController via UserContextService), who becomes ADMIN.
 */
@Data
public class CreateGroupDTO {

    @NotBlank(message = "name is required")
    @Size(min = 1, max = 100, message = "name must be between 1 and 100 characters")
    private String name;

    @NotEmpty(message = "at least one member is required in addition to the creator")
    private List<Long> memberIds;
}
