package com.tientien.common.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import lombok.Data;

@Data
public class PageRequestDTO {
    
    @Min(value = 0, message = "Page number must be >= 0")
    private int page = 0;
    
    @Min(value = 1, message = "Page size must be >= 1")
    @Max(value = 100, message = "Page size must be <= 100")
    private int size = 10;
    
    private String sortBy;
    
    private String sortDirection = "asc";
    
    public org.springframework.data.domain.Pageable toPageable() {
        if (sortBy != null && !sortBy.isEmpty()) {
            org.springframework.data.domain.Sort.Direction direction = 
                "desc".equalsIgnoreCase(sortDirection) ? 
                org.springframework.data.domain.Sort.Direction.DESC : 
                org.springframework.data.domain.Sort.Direction.ASC;
            
            return org.springframework.data.domain.PageRequest.of(page, size, 
                org.springframework.data.domain.Sort.by(direction, sortBy));
        }
        
        return org.springframework.data.domain.PageRequest.of(page, size);
    }
    
    public org.springframework.data.domain.Pageable toPageable(org.springframework.data.domain.Sort sort) {
        return org.springframework.data.domain.PageRequest.of(page, size, sort);
    }
    
    public org.springframework.data.domain.Pageable toPageable(org.springframework.data.domain.Sort.Direction direction, String... properties) {
        return org.springframework.data.domain.PageRequest.of(page, size, 
            org.springframework.data.domain.Sort.by(direction, properties));
    }
    
    public static PageRequestDTO of(int page, int size) {
        PageRequestDTO dto = new PageRequestDTO();
        dto.setPage(page);
        dto.setSize(size);
        return dto;
    }
    
    public static PageRequestDTO of(int page, int size, String sortBy, String sortDirection) {
        PageRequestDTO dto = new PageRequestDTO();
        dto.setPage(page);
        dto.setSize(size);
        dto.setSortBy(sortBy);
        dto.setSortDirection(sortDirection);
        return dto;
    }
}
