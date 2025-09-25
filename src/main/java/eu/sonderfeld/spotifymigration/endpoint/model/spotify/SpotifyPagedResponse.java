package eu.sonderfeld.spotifymigration.endpoint.model.spotify;

import java.util.List;

public interface SpotifyPagedResponse<T> {
    List<T> getItems();
    int getLimit();
    int getTotal();
}
