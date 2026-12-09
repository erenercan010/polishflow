package com.polishflow.dto;

/** Whether natural server-side Polish speech is on, and with which voice. */
public record SpeechStatusResponse(boolean enabled, String voice) {
}
