package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftReplaceRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class VolunteerShiftService {

    private final VolunteerShiftRepository listings;
    private final OrganizerProfileRepository profiles;

    public VolunteerShiftService(VolunteerShiftRepository listings, OrganizerProfileRepository profiles) {
        this.listings = listings;
        this.profiles = profiles;
    }

    @Transactional
    public VolunteerShiftResponse create(VolunteerShiftCreateRequest request) {
        OrganizerProfile owner = findOwner(request.ownerId());
        VolunteerShift listing = new VolunteerShift(request.title().strip(), request.description().strip(),
                owner, Tags.normalize(request.causeTags()));
        return toResponse(listings.save(listing));
    }

    public List<VolunteerShiftResponse> findAll() {
        return listings.findAll().stream().map(this::toResponse).toList();
    }

    public VolunteerShiftResponse findById(Long id) {
        return toResponse(findListing(id));
    }

    @Transactional
    public VolunteerShiftResponse replace(Long id, VolunteerShiftReplaceRequest request) {
        VolunteerShift listing = findListing(id);
        OrganizerProfile owner = findOwner(request.ownerId());
        listing.update(request.title().strip(), request.description().strip(), owner, Tags.normalize(request.causeTags()));
        return toResponse(listings.save(listing));
    }

    @Transactional
    public VolunteerShiftResponse patch(Long id, VolunteerShiftPatchRequest request) {
        VolunteerShift listing = findListing(id);
        String title = Objects.requireNonNullElse(request.title(), listing.getTitle()).strip();
        String description = Objects.requireNonNullElse(request.description(), listing.getDescription()).strip();
        OrganizerProfile owner = request.ownerId() == null ? listing.getOwner() : findOwner(request.ownerId());
        Set<String> causeTags = request.causeTags() == null ? listing.getCauseTags() : Tags.normalize(request.causeTags());
        listing.update(title, description, owner, causeTags);
        return toResponse(listings.save(listing));
    }

    public List<VolunteerShiftResponse> searchByTag(String tag) {
        return listings.findDistinctByTag(tag.strip()).stream().map(this::toResponse).toList();
    }

    public List<VolunteerShiftResponse> findByOwnerId(Long ownerId) {
        findOwner(ownerId);
        return listings.findByOwner_Id(ownerId).stream().map(this::toResponse).toList();
    }

    private VolunteerShift findListing(Long id) {
        return listings.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Volunteer shift not found"));
    }

    private OrganizerProfile findOwner(Long ownerId) {
        return profiles.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Organizer profile not found"));
    }

    private VolunteerShiftResponse toResponse(VolunteerShift listing) {
        return new VolunteerShiftResponse(listing.getId(), listing.getTitle(), listing.getDescription(),
                listing.getOwner().getId(), listing.getCauseTags().stream().sorted().toList());
    }
}
