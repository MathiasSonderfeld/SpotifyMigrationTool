package eu.sonderfeld.spotifymigration.endpoint.service;


import eu.sonderfeld.spotifymigration.endpoint.exception.RateLimitException;
import eu.sonderfeld.spotifymigration.endpoint.model.Playlist;
import eu.sonderfeld.spotifymigration.endpoint.model.Song;
import eu.sonderfeld.spotifymigration.endpoint.model.spotify.SpotifyLibraryResponse;
import eu.sonderfeld.spotifymigration.endpoint.model.spotify.SpotifyPagedResponse;
import eu.sonderfeld.spotifymigration.endpoint.model.spotify.SpotifyPlaylistResponse;
import lombok.AccessLevel;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.util.List;

@Service
@CustomLog
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SpotifyService {
    
    private static final int INITIAL_BATCH_SIZE = 50;
    private static final int PARALLELISM = 5;
    
    OAuth2AuthorizedClientService authorizedClientService;
    
    WebClient webClient = WebClient.builder()
        .baseUrl("https://api.spotify.com/v1")
        .build();
    
    public <T, R extends SpotifyPagedResponse<T>> Mono<List<T>> fetchPagedResource(Authentication authentication, String baseUrl, Class<R> responseType) {
        OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
        OAuth2AuthorizedClient client = authorizedClientService.loadAuthorizedClient(
            oauthToken.getAuthorizedClientRegistrationId(),
            oauthToken.getName()
        );
        
        if (client == null || client.getAccessToken() == null) {
            log.error("No valid OAuth2 access token found for user {}", oauthToken.getName());
            return Mono.error(new IllegalStateException("No valid OAuth2 access token found for user"));
        }
        
        String accessToken = client.getAccessToken().getTokenValue();
        String firstUrl = baseUrl + "?limit=" + INITIAL_BATCH_SIZE;
        
        return fetchSpotifyResource(accessToken, firstUrl, responseType)
            .flatMapMany(firstPage -> {
                if (firstPage == null || firstPage.getItems() == null) {
                    log.warn("First response from Spotify is empty for URL {}", baseUrl);
                    return Flux.empty();
                }
                
                int total = firstPage.getTotal();
                int limit = firstPage.getLimit();
                List<T> firstItems = firstPage.getItems();
                
                Flux<T> remainingItems = Flux.range(1, (total - 1) / limit)
                    .map(i -> i * limit)
                    .flatMap(offset -> {
                        String url = baseUrl + "?limit=" + limit + "&offset=" + offset;
                        return fetchSpotifyResource(accessToken, url, responseType)
                            .flatMapMany(resp -> resp != null && resp.getItems() != null
                                ? Flux.fromIterable(resp.getItems())
                                : Flux.empty());
                    }, PARALLELISM);
                
                return Flux.fromIterable(firstItems).concatWith(remainingItems);
            })
            .collectList();
    }
    
    private <T> Mono<T> fetchSpotifyResource(String accessToken, String url, Class<T> responseType) {
        return webClient.get()
            .uri(url)
            .header("Authorization", "Bearer " + accessToken)
            .retrieve()
            .onStatus(HttpStatus.TOO_MANY_REQUESTS::isSameCodeAs, response -> {
                String retryAfterHeader = response.headers().asHttpHeaders().getFirst("Retry-After");
                int retryAfterSeconds = 1;
                if (retryAfterHeader != null) {
                    try {
                        retryAfterSeconds = Integer.parseInt(retryAfterHeader);
                    } catch (NumberFormatException ignored) {
                        log.warn("Invalid Retry-After header: {}", retryAfterHeader);
                    }
                }
                log.warn("Rate limit hit (429). Retrying after {} seconds", retryAfterSeconds);
                return Mono.error(new RateLimitException(retryAfterSeconds));
            })
            .onStatus(HttpStatusCode::isError, response -> response
                .bodyToMono(String.class)
                .flatMap(body -> {
                    log.error("Spotify API error: {} - {}", response.statusCode(), body);
                    return Mono.error(new RuntimeException("Spotify API error: " +
                        response.statusCode() + " - " + body));
                }))
            .bodyToMono(responseType)
            .retryWhen(
                Retry.from(companion -> companion.flatMap(rs -> {
                    if (rs.failure() instanceof RateLimitException ex) {
                        log.info("Retrying after {} seconds due to rate limit", ex.getRetryAfterSeconds());
                        return Mono.delay(Duration.ofSeconds(ex.getRetryAfterSeconds()));
                    }
                    return Mono.error(rs.failure());
                }))
            )
            .doOnError(e -> log.error("Error fetching {}: {}", url, e.getMessage()));
    }
    
    public Mono<List<Song>> getUserLibrary(Authentication authentication) {
        return fetchPagedResource(authentication, "/me/tracks", SpotifyLibraryResponse.class)
            .map(list -> list.stream().map(Song::fromSpotifyTrack).toList());
    }
    
    public Mono<List<Playlist>> getUserPlaylists(Authentication authentication) {
        return fetchPagedResource(authentication, "/me/playlists", SpotifyPlaylistResponse.class)
            .flatMapMany(list -> Flux.fromIterable(list)
                .flatMap(playlist -> fetchPagedResource(authentication, "/playlists/" + playlist.getId() + "/tracks", SpotifyLibraryResponse.class)
                    .map(songlist -> Playlist.builder()
                        .name(playlist.getName())
                        .songs(songlist.stream().map(Song::fromSpotifyTrack).toList())
                        .build())))
            .collectList();
    }
}




