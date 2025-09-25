package eu.sonderfeld.spotifymigration.endpoint;

import eu.sonderfeld.spotifymigration.endpoint.model.Playlist;
import eu.sonderfeld.spotifymigration.endpoint.model.Song;
import eu.sonderfeld.spotifymigration.endpoint.service.SpotifyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import reactor.core.publisher.Mono;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class SpotifyController {

    private final SpotifyService spotifyService;

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        if (authentication != null && authentication.isAuthenticated()) {
            OAuth2User user = (OAuth2User) authentication.getPrincipal();
            model.addAttribute("username", user.getAttribute("display_name"));
            model.addAttribute("userId", user.getAttribute("id"));
            return "dashboard";
        }
        return "redirect:/";
    }

    @GetMapping("/library")
    @ResponseBody
    public Mono<ResponseEntity<List<Song>>> getLibrary(Authentication authentication) {
        return spotifyService.getUserLibrary(authentication)
                .map(list -> ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Content-Disposition", "attachment; filename=\"spotify-library.json\"")
                        .body(list));
    }



    @GetMapping("/playlists")
    @ResponseBody
    public Mono<ResponseEntity<List<Playlist>>> getPlaylists(Authentication authentication) {
        return spotifyService.getUserPlaylists(authentication)
                .map(list -> ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Content-Disposition", "attachment; filename=\"spotify-playlists.json\"")
                        .body(list));
    }
}
