package ru.rutmiit.aviachat.dto.audio;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TranscribeResponseDto {

    private String text;
}
