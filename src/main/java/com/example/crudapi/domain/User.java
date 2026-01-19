package com.example.crudapi.domain;

import java.time.LocalDateTime;

public record User(

        long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        LocalDateTime createdAt,
        LocalDateTime updateAt
) {
}
