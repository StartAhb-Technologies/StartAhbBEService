package com.example.startahb_chat_service.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/** requesterId comes from the JWT, not the body - see ChatController. */
@Data
public class AddMembersDTO {

    @NotEmpty(message = "userIds must contain at least one user")
    private List<Long> userIds;
}
