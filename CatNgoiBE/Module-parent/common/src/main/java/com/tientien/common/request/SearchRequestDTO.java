package com.tientien.common.request;

import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class SearchRequestDTO extends PageRequestDTO {
    
    @Size(max = 100, message = "Keyword must not exceed 100 characters")
    private String keyword;
    
    private String searchField;
    
    private String searchOperator = "contains";
    
    public boolean hasKeyword() {
        return keyword != null && !keyword.trim().isEmpty();
    }
    
    public String getKeyword() {
        return hasKeyword() ? keyword.trim() : null;
    }
    
    public static SearchRequestDTO of(String keyword, int page, int size) {
        SearchRequestDTO dto = new SearchRequestDTO();
        dto.setKeyword(keyword);
        dto.setPage(page);
        dto.setSize(size);
        return dto;
    }
    
    public static SearchRequestDTO of(String keyword, String searchField, int page, int size) {
        SearchRequestDTO dto = new SearchRequestDTO();
        dto.setKeyword(keyword);
        dto.setSearchField(searchField);
        dto.setPage(page);
        dto.setSize(size);
        return dto;
    }
}
