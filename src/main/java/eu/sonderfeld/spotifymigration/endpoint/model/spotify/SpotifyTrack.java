package eu.sonderfeld.spotifymigration.endpoint.model.spotify;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SpotifyTrack {
    @JsonProperty("added_at")
    String addedAt;
    Track track;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Track {
        String id;
        String name;
        List<Artist> artists;
        Album album;
        int duration_ms;
        boolean explicit;
        String href;
        int popularity;
        @JsonProperty("preview_url")
        String previewUrl;
        @JsonProperty("track_number")
        int trackNumber;
        String type;
        String uri;
        @JsonProperty("is_local")
        boolean isLocal;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class Artist {
        String id;
        String name;
        String type;
        String uri;
        String href;
    }

    @Data
    public static class Album {
        String id;
        String name;
        @JsonProperty("album_type")
        String albumType;
        @JsonProperty("total_tracks")
        int totalTracks;
        List<String> genres;
        String href;
        List<Image> images;
        @JsonProperty("release_date")
        String releaseDate;
        @JsonProperty("release_date_precision")
        String releaseDatePrecision;
        String type;
        String uri;
    }

    @Data
    public static class Image {
        String url;
        int height;
        int width;
    }
}
