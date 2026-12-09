package io.github.kudryavcAS.mediatracker.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@DiscriminatorValue("MOVIE")
public class Movie extends MediaItem {

    @Override
    public ContentType getContentType() {
        return ContentType.MOVIE;
    }
}