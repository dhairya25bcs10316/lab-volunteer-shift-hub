package edu.sst.volunteershifthub.repository;

import edu.sst.volunteershifthub.entity.OrganizerProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OrganizerProfileRepository extends JpaRepository<OrganizerProfile, Long> {

    Optional<OrganizerProfile> findByEmailIgnoreCase(String email);

    @Query(value = """
            select distinct record
            from OrganizerProfile record join record.causes storedTag
            where lower(storedTag) = lower(:tag)
            """, countQuery = """
            select count(distinct record.id)
            from OrganizerProfile record join record.causes storedTag
            where lower(storedTag) = lower(:tag)
            """)
    Page<OrganizerProfile> findDistinctByTag(@Param("tag") String tag, Pageable pageable);
}
