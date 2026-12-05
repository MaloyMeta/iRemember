package com.maloy.iremember.dto.clientNote;

import jakarta.validation.constraints.NotBlank;

public record ClientNoteRequest(
        @NotBlank(message = "Text is required") String text
) {
}
