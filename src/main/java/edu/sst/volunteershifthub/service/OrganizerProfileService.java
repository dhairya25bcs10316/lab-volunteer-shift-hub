package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfilePageResponse;
import edu.sst.volunteershifthub.dto.OrganizerProfilePatchRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileReplaceRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.exception.DuplicateOrganizerProfileEmailException;
import edu.sst.volunteershifthub.exception.InvalidRequestException;
import edu.sst.volunteershifthub.exception.OrganizerProfileNotFoundException;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Objects;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class OrganizerProfileService {

    private final OrganizerProfileRepository profiles;

    public OrganizerProfileService(OrganizerProfileRepository profiles) {
        this.profiles = profiles;
    }

    @Transactional
    public OrganizerProfileResponse create(OrganizerProfileCreateRequest request) {
        String email = availableEmail(request.email(), null);
        OrganizerProfile profile = new OrganizerProfile(request.organizationName().strip(), email,
                request.mission().strip(), Tags.normalize(request.causes()));
        return save(profile);
    }

    public OrganizerProfilePageResponse findAll(int page, int size) {
        return toPageResponse(Pages.fetch(page, size, profiles::findAll));
    }

    public OrganizerProfileResponse findById(Long id) {
        return toResponse(findProfile(id));
    }

    @Transactional
    public OrganizerProfileResponse replace(Long id, OrganizerProfileReplaceRequest request) {
        OrganizerProfile profile = findProfile(id);
        String email = availableEmail(request.email(), id);
        profile.update(request.organizationName().strip(), email, request.mission().strip(),
                Tags.normalize(request.causes()));
        return save(profile);
    }

    @Transactional
    public OrganizerProfileResponse patch(Long id, OrganizerProfilePatchRequest request) {
        OrganizerProfile profile = findProfile(id);
        String organizationName = Objects.requireNonNullElse(request.organizationName(), profile.getOrganizationName()).strip();
        String mission = Objects.requireNonNullElse(request.mission(), profile.getMission()).strip();
        String email = request.email() == null ? profile.getEmail() : availableEmail(request.email(), id);
        Set<String> causes = request.causes() == null ? profile.getCauses() : Tags.normalize(request.causes());
        profile.update(organizationName, email, mission, causes);
        return save(profile);
    }

    public OrganizerProfilePageResponse searchByTag(String tag, int page, int size) {
        return toPageResponse(Pages.fetch(page, size, pageable -> profiles.findDistinctByTag(tag, pageable)));
    }

    private OrganizerProfile findProfile(Long id) {
        return profiles.findById(id)
                .orElseThrow(() -> new OrganizerProfileNotFoundException(id));
    }

    private String availableEmail(String value, Long currentId) {
        String email = value.strip().toLowerCase(Locale.ROOT);
        if (email.length() > 254) {
            throw new InvalidRequestException("Email exceeds 254 characters after normalization");
        }
        profiles.findByEmailIgnoreCase(email)
                .filter(profile -> !profile.getId().equals(currentId))
                .ifPresent(profile -> {
                    throw new DuplicateOrganizerProfileEmailException();
                });
        return email;
    }

    private OrganizerProfileResponse save(OrganizerProfile profile) {
        try {
            OrganizerProfile saved = profiles.save(profile);
            profiles.flush();
            return toResponse(saved);
        } catch (DataIntegrityViolationException exception) {
            // The unique constraint also covers requests that pass the lookup at the same time.
            if (exception.getCause() instanceof ConstraintViolationException violation
                    && "23505".equals(violation.getSQLState())) {
                throw new DuplicateOrganizerProfileEmailException();
            }
            throw exception;
        }
    }

    private OrganizerProfilePageResponse toPageResponse(Page<OrganizerProfile> page) {
        Page<OrganizerProfileResponse> responses = page.map(this::toResponse);
        boolean noMatches = responses.getTotalElements() == 0;
        return new OrganizerProfilePageResponse(responses.getContent(), responses.getNumber(),
                responses.getSize(), responses.getTotalElements(), responses.getTotalPages(),
                noMatches || responses.isFirst(), responses.getNumber() >= responses.getTotalPages() - 1);
    }

    private OrganizerProfileResponse toResponse(OrganizerProfile profile) {
        return new OrganizerProfileResponse(profile.getId(), profile.getOrganizationName(), profile.getEmail(),
                profile.getMission(), profile.getCauses().stream().sorted().toList());
    }
}
