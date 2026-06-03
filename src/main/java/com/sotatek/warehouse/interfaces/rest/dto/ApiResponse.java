package com.sotatek.warehouse.interfaces.rest.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.ALWAYS)
public record ApiResponse<T>(T data, ApiError error) {
    public static <T> ApiResponse<T> ok(T data) { return new ApiResponse<>(data, null); }
    public static <T> ApiResponse<T> fail(ApiError error) { return new ApiResponse<>(null, error); }
}
