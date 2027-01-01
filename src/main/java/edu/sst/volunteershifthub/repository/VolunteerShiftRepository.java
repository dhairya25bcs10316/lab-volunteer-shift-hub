package edu.sst.volunteershifthub.repository;

import edu.sst.volunteershifthub.entity.VolunteerShift;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VolunteerShiftRepository extends JpaRepository<VolunteerShift, Long> {

    @Query(value = """
            select distinct record
            from VolunteerShift record join record.causeTags storedTag
            where lower(storedTag) = lower(:tag)
            """, countQuery = """
            select count(distinct record.id)
            from VolunteerShift record join record.causeTags storedTag
            where lower(storedTag) = lower(:tag)
            """)
    Page<VolunteerShift> findDistinctByTag(@Param("tag") String tag, Pageable pageable);

    Page<VolunteerShift> findByOwner_Id(Long ownerId, Pageable pageable);
}
