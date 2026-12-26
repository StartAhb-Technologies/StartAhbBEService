package startup.backend.meetinglanding.dto;

import lombok.Data;

import java.util.List;

@Data
public class AuthUsersResponse {

    private int code;
    private boolean success;
    private String message;
    private List<UserDto> data;
}