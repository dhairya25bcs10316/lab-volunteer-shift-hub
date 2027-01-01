package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.exception.InvalidRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.function.Function;

final class Pages {

    private Pages() {
    }

    static <T> Page<T> fetch(int page, int size, Function<Pageable, Page<T>> query) {
        if (page < 0 || size < 1 || size > 100) {
            throw new InvalidRequestException("Page must be non-negative and size must be between 1 and 100");
        }
        Sort order = Sort.by("id").ascending();
        PageRequest request = PageRequest.of(page, size, order);
        if (request.getOffset() <= Integer.MAX_VALUE) {
            return query.apply(request);
        }
        // JPA accepts an int offset. Read the total without asking it to apply a larger offset.
        long total = query.apply(PageRequest.of(0, 1, order)).getTotalElements();
        return new PageImpl<>(List.of(), request, total);
    }
}
