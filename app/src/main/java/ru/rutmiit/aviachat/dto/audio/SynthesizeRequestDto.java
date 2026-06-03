package ru.rutmiit.aviachat.dto.audio;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SynthesizeRequestDto {

    @NotBlank
    private String text;
}
