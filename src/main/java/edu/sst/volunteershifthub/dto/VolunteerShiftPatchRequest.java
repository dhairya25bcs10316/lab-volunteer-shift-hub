package edu.sst.volunteershifthub.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public class VolunteerShiftPatchRequest {

    @JsonSetter(nulls = Nulls.FAIL)
    @Pattern(regexp = "(?sU).*\\S.*") @Size(max = 160)
    private String title;

    @JsonSetter(nulls = Nulls.FAIL)
    @Pattern(regexp = "(?sU).*\\S.*") @Size(max = 2000)
    private String description;

    @JsonSetter(nulls = Nulls.FAIL)
    @Positive
    private Long ownerId;

    @JsonSetter(nulls = Nulls.FAIL)
    @Size(max = 20)
    private List<@NotBlank @Size(max = 80) String> causeTags;

    public String title() {
        return title;
    }

    public String description() {
        return description;
    }

    public Long ownerId() {
        return ownerId;
    }

    public List<String> causeTags() {
        return causeTags;
    }
}
