package com.example.startahb_chat_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** requesterId comes from the JWT, not the body - see ChatController. */
@Data
public class RenameGroupDTO {

    @NotBlank(message = "name is required")
    @Size(min = 1, max = 100, message = "name must be between 1 and 100 characters")
    private String name;
}
