package com.nexus.iam.dto.response;

import com.nexus.iam.entities.enums.TeamRole;
import lombok.Data;

import java.sql.Timestamp;
import java.util.List;

/**
 * A team the user belongs to, enriched with the user's own membership details and the team roster.
 * Used by the employee-facing "My Team" view.
 */
@Data
public class TeamMembershipResponse {

    private Long teamId;
    private String teamName;
    private String description;
    private Long departmentId;
    private String departmentName;
    private Integer memberCount;

    // The requesting user's membership
    private Long memberId;
    private TeamRole role;
    private Integer hierarchyLevel;
    private String teamPosition;
    private Timestamp assignedAt;
    private Boolean isLead;
    /** False once the membership ended (member removed) or the team was deleted. */
    private Boolean isActive;
    /** Best-known end of the membership; only set for previous teams. */
    private Timestamp leftAt;

    private TeamMemberResponse.TeamMemberSummary manager;
    private TeamMemberResponse.TeamMemberSummary teamLead;
    private List<MemberSummary> members;

    @Data
    public static class MemberSummary {
        private Long memberId;
        private Long userId;
        private String userName;
        private String userEmail;
        private TeamRole role;
        private Integer hierarchyLevel;
        private String teamPosition;
        private Long managerId;
    }
}
