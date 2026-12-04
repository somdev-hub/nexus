package com.nexus.iam.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "t_documents", schema = "iam")
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String documentName;

    private String documentType;

    private String documentUrl;

    private String documentExtension;

    @ManyToOne
    @JoinColumn(name = "organization_id")
    @JsonBackReference(value = "organization-documents")
    private Organization organization;
}
