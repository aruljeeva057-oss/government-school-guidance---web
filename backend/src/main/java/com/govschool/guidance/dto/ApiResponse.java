package com.govschool.guidance.dto;

/** Every endpoint returns this same JSON shape. */
public record ApiResponse<T>(boolean success, String message, T data) {
    public static <T> ApiResponse<T> ok(T data) { return new ApiResponse<>(true, "OK", data); }
    public static <T> ApiResponse<T> ok(String message, T data) { return new ApiResponse<>(true, message, data); }
    public static <T> ApiResponse<T> error(String message, T data) { return new ApiResponse<>(false, message, data); }
}
