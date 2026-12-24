package com.fitness.SocialService.client;


import com.fitness.SocialService.dto.response.MediaOwnershipResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@RequiredArgsConstructor
public class MediaClient {

    private final WebClient mediaServiceWebClient;

    public boolean checkMediaOwnership(String mediaId) {

        MediaOwnershipResponse response =
                mediaServiceWebClient.get()
                        .uri(
                                "/internal/media/{mediaId}/ownership",
                                mediaId
                        )
                        .retrieve()
                        .bodyToMono(MediaOwnershipResponse.class)
                        .block();

        return response != null && response.owned();
    }
}