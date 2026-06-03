package ru.rutmiit.aviachat.service.llm;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BrainMessageDto {

    private String role;
    private String content;
}
