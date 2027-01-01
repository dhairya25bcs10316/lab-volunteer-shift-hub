package edu.sst.volunteershifthub.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import edu.sst.volunteershifthub.validation.TrimmedSize;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public class OrganizerProfilePatchRequest {

    @JsonSetter(nulls = Nulls.FAIL)
    @TrimmedSize(min = 2, max = 100)
    private String organizationName;

    @JsonSetter(nulls = Nulls.FAIL)
    @Size(min = 1, max = 254) @Email @TrimmedSize(min = 1, max = 254)
    private String email;

    @JsonSetter(nulls = Nulls.FAIL)
    @TrimmedSize(min = 5, max = 1000)
    private String mission;

    @JsonSetter(nulls = Nulls.FAIL)
    @Size(max = 10)
    private List<@NotBlank @TrimmedSize(min = 1, max = 40) String> causes;

    public String organizationName() {
        return organizationName;
    }

    public String email() {
        return email;
    }

    public String mission() {
        return mission;
    }

    public List<String> causes() {
        return causes;
    }
}
