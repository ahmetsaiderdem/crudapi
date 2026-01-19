package com.example.crudapi.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public class UserDtos {

    public record UserCreateRequest(
            @NotBlank String firstName,
            @NotBlank String lastName,
            @NotBlank @Email String email,
            String phone
    ){}

    public record UserRespone(
            long id,
            String firstName,
            String lastName,
            String email,
            String phone,
            LocalDateTime createdAt,
            LocalDateTime updateAt
    ){}

    public record UserUpdateRequest(
            @NotBlank String firstName,
            @NotBlank String lastName,
            @NotBlank @Email String email,
            String phone
    ){}

    public record PagedUsersResponse(
            java.util.List<UserRespone> items,
            int limit,
            int offset,
            long total
    ){}

    public record UserPatchRequest(
            String firstName,
            String lastName,
            String email,
            String phone
    ){}
}
