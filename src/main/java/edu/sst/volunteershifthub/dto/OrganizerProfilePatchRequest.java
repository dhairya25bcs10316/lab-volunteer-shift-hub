package edu.sst.volunteershifthub.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public class OrganizerProfilePatchRequest {

    @JsonSetter(nulls = Nulls.FAIL)
    @Pattern(regexp = "(?sU).*\\S.*") @Size(max = 120)
    private String organizationName;

    @JsonSetter(nulls = Nulls.FAIL)
    @Pattern(regexp = "(?sU).*\\S.*") @Email @Size(max = 254)
    private String email;

    @JsonSetter(nulls = Nulls.FAIL)
    @Pattern(regexp = "(?sU).*\\S.*") @Size(max = 2000)
    private String mission;

    @JsonSetter(nulls = Nulls.FAIL)
    @Size(max = 20)
    private List<@NotBlank @Size(max = 80) String> causes;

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
