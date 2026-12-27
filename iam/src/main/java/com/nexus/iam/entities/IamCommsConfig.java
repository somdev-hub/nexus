package com.nexus.iam.entities;

import com.nexus.iam.entities.enums.CommType;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

@Data
@Entity
@Table(name = "t_iam_comms_config", schema = "iam")
public class IamCommsConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long iamCommsConfigId;

    @Column(unique = true)
    private String commsTriggerPoint;

    @Column(unique = true)
    private String templateName;

    @Enumerated(EnumType.STRING)
    private CommType commType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<Map<String, String>> commParams;

    @CreationTimestamp
    private Timestamp createdAt;

    @UpdateTimestamp
    private Timestamp updatedAt;

    private Boolean isActive;

    @PrePersist
    protected void onCreate() {
        if (isActive == null) {
            isActive = true;
        }
    }
}
