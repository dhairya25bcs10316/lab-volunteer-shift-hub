package edu.sst.volunteershifthub.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import edu.sst.volunteershifthub.validation.TrimmedSize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public class VolunteerShiftPatchRequest {

    @JsonSetter(nulls = Nulls.FAIL)
    @TrimmedSize(min = 2, max = 100)
    private String title;

    @JsonSetter(nulls = Nulls.FAIL)
    @TrimmedSize(min = 5, max = 1000)
    private String description;

    @JsonSetter(nulls = Nulls.FAIL)
    @Positive
    private Long ownerId;

    @JsonSetter(nulls = Nulls.FAIL)
    @Size(max = 10)
    private List<@NotBlank @TrimmedSize(min = 1, max = 40) String> causeTags;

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
