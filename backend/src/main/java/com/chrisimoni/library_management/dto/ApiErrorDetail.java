package com.chrisimoni.library_management.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class ApiErrorDetail {
    private String field;
    private String message;
}


