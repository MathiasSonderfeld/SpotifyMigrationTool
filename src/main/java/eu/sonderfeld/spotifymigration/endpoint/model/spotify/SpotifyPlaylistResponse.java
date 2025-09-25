package eu.sonderfeld.spotifymigration.endpoint.model.spotify;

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
public class SpotifyPlaylistResponse implements SpotifyPagedResponse<SpotifyPlaylist> {
    List<SpotifyPlaylist> items;
    int total;
    int limit;
}

