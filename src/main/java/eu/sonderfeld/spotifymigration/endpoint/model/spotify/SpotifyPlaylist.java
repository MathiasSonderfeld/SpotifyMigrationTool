package eu.sonderfeld.spotifymigration.endpoint.model.spotify;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SpotifyPlaylist {
    String id;
    String name;
    String description;
    boolean collaborative;
    String href;
    int tracksTotal;
}

