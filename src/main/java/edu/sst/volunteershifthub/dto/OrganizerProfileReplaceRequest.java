package edu.sst.volunteershifthub.dto;

import edu.sst.volunteershifthub.validation.TrimmedSize;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record OrganizerProfileReplaceRequest(
        @NotBlank @TrimmedSize(min = 2, max = 100) String organizationName,
        @NotBlank @Size(max = 254) @Email String email,
        @NotBlank @TrimmedSize(min = 5, max = 1000) String mission,
        @NotNull @Size(max = 10) List<@NotBlank @TrimmedSize(min = 1, max = 40) String> causes
) {
}
