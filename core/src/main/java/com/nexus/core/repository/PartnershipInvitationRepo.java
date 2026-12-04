package com.nexus.core.repository;

import com.nexus.core.model.entities.PartnershipInvitation;
import com.nexus.core.model.enums.PartnershipInvitationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PartnershipInvitationRepo extends JpaRepository<PartnershipInvitation, Long> {

    Optional<List<PartnershipInvitation>> findByInvitingOrgAccountId(Long orgId);

    Optional<List<PartnershipInvitation>> findByInvitedOrgAccountId(Long orgId);

    Optional<List<PartnershipInvitation>> findByInvitingOrgAccountIdAndStatus(Long orgId,
                                                                              PartnershipInvitationStatus status);

    Optional<List<PartnershipInvitation>> findByInvitedOrgAccountIdAndStatus(Long orgId,
                                                                             PartnershipInvitationStatus status);

    Optional<PartnershipInvitation> findByInvitationId(Long invitationId);

    Optional<PartnershipInvitation> findByInvitationIdAndInvitingOrgAccountId(Long invitationId, Long orgId);

    Optional<PartnershipInvitation> findByInvitationIdAndInvitedOrgAccountId(Long invitationId, Long orgId);

    @Query("SELECT i FROM PartnershipInvitation i WHERE i.invitedOrg.accountId = :orgId AND i.status = 'PENDING' AND i.expiresAt > CURRENT_TIMESTAMP AND i.isActive = true")
    Optional<List<PartnershipInvitation>> findPendingInvitationsForOrg(@Param("orgId") Long orgId);

    // New methods with Pageable support
    Page<PartnershipInvitation> findByInvitingOrgAccountId(Long orgId, Pageable pageable);

    Page<PartnershipInvitation> findByInvitedOrgAccountId(Long orgId, Pageable pageable);

    @Query("SELECT i FROM PartnershipInvitation i WHERE i.invitedOrg.accountId = :orgId AND i.status = 'PENDING' AND i.expiresAt > CURRENT_TIMESTAMP AND i.isActive = true")
    Page<PartnershipInvitation> findPendingInvitationsForOrg(@Param("orgId") Long orgId, Pageable pageable);

    boolean existsByInvitingOrgAccountIdAndInvitedOrgAccountIdAndStatus(Long invitingOrgId, Long invitedOrgId,
                                                                        PartnershipInvitationStatus status);
}