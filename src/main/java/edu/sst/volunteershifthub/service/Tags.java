package edu.sst.volunteershifthub.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

final class Tags {

    private Tags() {
    }

    static Set<String> normalize(List<String> values) {
        Set<String> tags = new HashSet<>();
        for (String value : values) {
            String normalized = value.strip().toLowerCase(Locale.ROOT);
            if (normalized.length() > 80) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag exceeds 80 characters after normalization");
            }
            tags.add(normalized);
        }
        return tags;
    }
}
