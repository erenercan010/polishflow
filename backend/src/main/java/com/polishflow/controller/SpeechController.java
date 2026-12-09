package com.polishflow.controller;

import com.polishflow.dto.SpeechStatusResponse;
import com.polishflow.security.AuthenticatedUser;
import com.polishflow.service.SpeechService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@Tag(name = "Pronunciation")
public class SpeechController {

    private final SpeechService speechService;

    public SpeechController(SpeechService speechService) {
        this.speechService = speechService;
    }

    @GetMapping("/api/tts/status")
    public SpeechStatusResponse status() {
        return new SpeechStatusResponse(speechService.isEnabled(), speechService.voice());
    }

    /** MP3 of a Polish text. The same text always gives the same audio, so the browser may keep it. */
    @GetMapping(value = "/api/tts", produces = "audio/mpeg")
    public ResponseEntity<byte[]> speak(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                        @RequestParam @NotBlank @Size(max = SpeechService.MAX_TEXT_LENGTH) String text,
                                        @RequestParam(defaultValue = "false") boolean slow) {
        byte[] audio = speechService.speak(currentUser.id(), text, slow);
        return ResponseEntity.ok()
                .contentType(MediaType.valueOf("audio/mpeg"))
                .cacheControl(CacheControl.maxAge(Duration.ofDays(7)).cachePrivate())
                .body(audio);
    }
}
