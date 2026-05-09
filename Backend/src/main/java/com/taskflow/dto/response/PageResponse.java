package com.taskflow.dto.response;

import lombok.*;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {
    private boolean success;
    private List<T> data;
    private int     count;
    private long    total;
    private int     page;
    private int     totalPages;

    public static <E, T> PageResponse<T> from(Page<E> page, Function<E, T> mapper) {
        return PageResponse.<T>builder()
            .success(true)
            .data(page.getContent().stream().map(mapper).toList())
            .count(page.getNumberOfElements())
            .total(page.getTotalElements())
            .page(page.getNumber() + 1)
            .totalPages(page.getTotalPages())
            .build();
    }
}
