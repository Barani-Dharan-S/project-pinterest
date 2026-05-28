package com.pinterest.automation.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateUserProfileRequest {
    @Size(max = 50)
    private String firstName;

    @Size(max = 50)
    private String lastName;

    @Size(max = 250)
    private String bio;

    @Size(max = 20)
    private String phoneNumber;
}
