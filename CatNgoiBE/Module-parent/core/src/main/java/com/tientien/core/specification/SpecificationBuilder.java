package com.tientien.core.specification;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class SpecificationBuilder<T> {
    
    private final List<SearchCriteria> criteria;
    
    public SpecificationBuilder() {
        this.criteria = new ArrayList<>();
    }
    
    public SpecificationBuilder<T> with(String key, SearchOperation operation, Object value) {
        criteria.add(new SearchCriteria(key, operation, value));
        return this;
    }
    
    public SpecificationBuilder<T> with(SearchCriteria criteria) {
        this.criteria.add(criteria);
        return this;
    }
    
    public Specification<T> build() {
        if (criteria.isEmpty()) {
            return null;
        }
        
        List<Specification<T>> specifications = new ArrayList<>();
        
        for (SearchCriteria criterion : criteria) {
            specifications.add(toSpecification(criterion));
        }
        
        Specification<T> result = specifications.get(0);
        for (int i = 1; i < specifications.size(); i++) {
            result = Specification.where(result).and(specifications.get(i));
        }
        
        return result;
    }
    
    private Specification<T> toSpecification(SearchCriteria criteria) {
        return (root, query, cb) -> {
            if (criteria.getOperation() == null) {
                return null;
            }
            
            switch (criteria.getOperation()) {
                case EQUALITY:
                    return cb.equal(root.get(criteria.getKey()), criteria.getValue());
                case NEGATION:
                    return cb.notEqual(root.get(criteria.getKey()), criteria.getValue());
                case GREATER_THAN:
                    return cb.greaterThan(root.get(criteria.getKey()), (Comparable) criteria.getValue());
                case LESS_THAN:
                    return cb.lessThan(root.get(criteria.getKey()), (Comparable) criteria.getValue());
                case LIKE:
                    return cb.like(cb.lower(root.get(criteria.getKey())), "%" + criteria.getValue().toString().toLowerCase() + "%");
                case STARTS_WITH:
                    return cb.like(cb.lower(root.get(criteria.getKey())), criteria.getValue().toString().toLowerCase() + "%");
                case ENDS_WITH:
                    return cb.like(cb.lower(root.get(criteria.getKey())), "%" + criteria.getValue().toString().toLowerCase());
                case CONTAINS:
                    return cb.like(cb.lower(root.get(criteria.getKey())), "%" + criteria.getValue().toString().toLowerCase() + "%");
                case IN:
                    return root.get(criteria.getKey()).in(criteria.getValue());
                case NOT_IN:
                    return cb.not(root.get(criteria.getKey()).in(criteria.getValue()));
                case IS_NULL:
                    return cb.isNull(root.get(criteria.getKey()));
                case IS_NOT_NULL:
                    return cb.isNotNull(root.get(criteria.getKey()));
                case BETWEEN:
                    Object[] values = (Object[]) criteria.getValue();
                    return cb.between(root.get(criteria.getKey()), (Comparable) values[0], (Comparable) values[1]);
                default:
                    return null;
            }
        };
    }
    
    public static class SearchCriteria {
        private final String key;
        private final SearchOperation operation;
        private final Object value;
        
        public SearchCriteria(String key, SearchOperation operation, Object value) {
            this.key = key;
            this.operation = operation;
            this.value = value;
        }
        
        public String getKey() {
            return key;
        }
        
        public SearchOperation getOperation() {
            return operation;
        }
        
        public Object getValue() {
            return value;
        }
    }
    
    public enum SearchOperation {
        EQUALITY, NEGATION, GREATER_THAN, LESS_THAN, LIKE, STARTS_WITH, ENDS_WITH, 
        CONTAINS, IN, NOT_IN, IS_NULL, IS_NOT_NULL, BETWEEN
    }
}
