package com.internlink.core.infrastructure.persistence.jpa;

import com.internlink.core.shared.enums.ApplicationStatus;
import com.internlink.core.shared.enums.OfferStatus;
import com.internlink.core.domain.recruitment.PlacementOffer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaPlacementOfferRepository extends JpaRepository<PlacementOffer, UUID> {
    Optional<PlacementOffer> findByApplicationId(UUID applicationId);
    List<PlacementOffer> findByApplicationIdIn(Collection<UUID> applicationIds);
    List<PlacementOffer> findByStatus(OfferStatus status);
    List<PlacementOffer> findByStatusAndExpiresAtBefore(OfferStatus status, OffsetDateTime cutoff);
    List<PlacementOffer> findByStatusAndApplicationStatus(OfferStatus status, ApplicationStatus applicationStatus);

    @Query("SELECT COUNT(o) FROM PlacementOffer o WHERE o.application.job.id = :jobId "
        + "AND (o.status = 'ACCEPTED' OR (o.status = 'SENT' AND o.expiresAt > :now))")
    long countReservedPlaces(@Param("jobId") UUID jobId, @Param("now") OffsetDateTime now);

    @Query("""
        SELECT o FROM PlacementOffer o
        WHERE o.application.student.id = :studentId
          AND o.application.job.term.id = :termId
          AND o.id <> :excludeOfferId
          AND o.status = com.internlink.core.shared.enums.OfferStatus.SENT
    """)
    List<PlacementOffer> findOtherSentOffersByStudentAndTerm(
        @Param("studentId") UUID studentId,
        @Param("termId") UUID termId,
        @Param("excludeOfferId") UUID excludeOfferId
    );

    /** SV đã chấp nhận offer nào khác trong kỳ chưa (một truy vấn EXISTS thay vì tải mọi offer). */
    @Query("""
        SELECT COUNT(o) > 0 FROM PlacementOffer o
        WHERE o.application.student.id = :studentId
          AND o.application.job.term.id = :termId
          AND o.id <> :excludeOfferId
          AND o.status = com.internlink.core.shared.enums.OfferStatus.ACCEPTED
    """)
    boolean existsOtherAcceptedOfferByStudentAndTerm(
        @Param("studentId") UUID studentId,
        @Param("termId") UUID termId,
        @Param("excludeOfferId") UUID excludeOfferId
    );
}
