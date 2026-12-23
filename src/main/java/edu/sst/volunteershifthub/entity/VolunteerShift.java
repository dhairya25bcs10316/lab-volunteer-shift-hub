package edu.sst.volunteershifthub.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "volunteer_shifts")
public class VolunteerShift {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private OrganizerProfile owner;

    @ElementCollection
    @CollectionTable(name = "volunteer_shift_cause_tags", joinColumns = @JoinColumn(name = "shift_id"))
    @Column(name = "tag", nullable = false, length = 80)
    private Set<String> causeTags = new HashSet<>();

    protected VolunteerShift() {
    }

    public VolunteerShift(String title, String description, OrganizerProfile owner, Set<String> causeTags) {
        update(title, description, owner, causeTags);
    }

    public void update(String title, String description, OrganizerProfile owner, Set<String> causeTags) {
        this.title = title;
        this.description = description;
        this.owner = owner;
        this.causeTags.retainAll(causeTags);
        this.causeTags.addAll(causeTags);
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public OrganizerProfile getOwner() {
        return owner;
    }

    public Set<String> getCauseTags() {
        return causeTags;
    }
}
