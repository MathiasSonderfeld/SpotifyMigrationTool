# Spotify Transfer
![Java](https://img.shields.io/badge/Java-25-orange)
![Gradle](https://img.shields.io/badge/Gradle-9.1.0-blue)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.6-green)


A Spring Boot web application with Thymeleaf UI for exporting your Spotify profile data and eventually transferring it to other music streaming services.

## Current Features

- Web interface for Spotify data management
- Export playlists to JSON format
- Export liked/favorite tracks to JSON format
- Spotify Web API integration with OAuth2

## Prerequisites

- Java 25
- Gradle 9.1.0+
- Spotify Developer Account
- Spotify App credentials (Client ID and Client Secret)

## Setup

### 1. Spotify API Setup

1. Go to the [Spotify Developer Dashboard](https://developer.spotify.com/dashboard)
2. Create a new app
3. Note your Client ID and Client Secret
4. Add redirect URI: `http://127.0.0.1:8080/login/oauth2/code/spotify`

### 2. Application Configuration

Create an `application-local.yml` file in `src/main/resources/`:

```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          spotify:
            client-id: your_spotify_client_id
            client-secret: your_spotify_client_secret
```

**Alternative:** You can use environment variables instead of the local config file:

```bash
export SPRING_SECURITY_OAUTH2_CLIENT_REGISTRATION_SPOTIFY_CLIENT_ID=your_spotify_client_id
export SPRING_SECURITY_OAUTH2_CLIENT_REGISTRATION_SPOTIFY_CLIENT_SECRET=your_spotify_client_secret
```

## Installation

1. Clone the repository:
```bash
git clone https://github.com/yourusername/spotify-transfer.git
cd spotify-transfer
```

2. Build the project:
```bash
./gradlew build
```

3. Run the application:
```bash
./gradlew bootRun
```

## Usage
1. Start the application
2. Navigate to `http://127.0.0.1:8080/` to access the web interface
3. Click "Login with Spotify" to authenticate
4. Use the web interface to export your playlists and liked tracks

## License

This project is licensed under the AGPLv3 License - see the [LICENSE](LICENSE.MD) file for details.

## Disclaimer

This application is not affiliated with Spotify. Use responsibly and in accordance with Spotify's Terms of Service.
