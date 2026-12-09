package io.github.kudryavcAS.mediatracker.repo.spec;

import io.github.kudryavcAS.mediatracker.model.ContentType;
import io.github.kudryavcAS.mediatracker.model.MediaFormat;
import io.github.kudryavcAS.mediatracker.model.MediaItem;
import io.github.kudryavcAS.mediatracker.model.Movie;
import io.github.kudryavcAS.mediatracker.model.Series;
import io.github.kudryavcAS.mediatracker.model.WatchStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public final class MediaItemSpecifications {

    private MediaItemSpecifications() {
    }

    public static Specification<MediaItem> withFilters(ContentType contentType, List<MediaFormat> formats, WatchStatus status, String query, boolean archived) {
        return (root, criteriaQuery, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (contentType != null) {
                Class<? extends MediaItem> targetClass = switch (contentType) {
                    case MOVIE -> Movie.class;
                    case SERIES -> Series.class;
                };
                predicates.add(cb.equal(root.type(), targetClass));
            }

            if (formats != null && !formats.isEmpty()) {
                predicates.add(root.get("format").in(formats));
            }

            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            if (StringUtils.hasText(query)) {
                String searchPattern = "%" + query.toLowerCase() + "%";
                Predicate titleLike = cb.like(cb.lower(root.get("title")), searchPattern);
                Predicate directorLike = cb.like(cb.lower(cb.coalesce(root.get("directors"), "")), searchPattern);
                predicates.add(cb.or(titleLike, directorLike));
            }

            predicates.add(cb.equal(root.get("archived"), archived));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}