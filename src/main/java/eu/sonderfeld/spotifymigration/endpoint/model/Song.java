package eu.sonderfeld.spotifymigration.endpoint.model;

import eu.sonderfeld.spotifymigration.endpoint.model.spotify.SpotifyTrack;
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
public class Song {
    private String name;
    private List<String> artists;
    private String album;
    private int trackNumber;


    public static Song fromSpotifyTrack(SpotifyTrack track) {
        return Song.builder()
                .name(track.getTrack().getName())
                .album(track.getTrack().getAlbum().getName())
                .trackNumber(track.getTrack().getTrackNumber())
                .artists(track.getTrack().getArtists().stream()
                        .map(SpotifyTrack.Artist::getName)
                        .toList())
                .build();
    }
}
