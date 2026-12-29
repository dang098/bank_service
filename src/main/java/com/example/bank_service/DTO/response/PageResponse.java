package com.example.bank_service.DTO.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record PageResponse<T>(int currentPage, int pageSize, int totalPage, long totalElement, List<T> data) {}
