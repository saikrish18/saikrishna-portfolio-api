package dev.saikrishna.portfolio.api.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "projects")
@Getter
@Setter
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(name = "short_description", length = 500)
    private String shortDescription;

    private String description;

    private String company;

    private String role;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "project_type")
    private String projectType;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "categories", columnDefinition = "text[]", nullable = false)
    private List<String> categories = new ArrayList<>();

    @Column(nullable = false)
    private boolean featured = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContentStatus status = ContentStatus.DRAFT;

    @Column(name = "display_order", nullable = false)
    private int displayOrder = 0;

    @Column(name = "live_url")
    private String liveUrl;

    @Column(name = "repository_url")
    private String repositoryUrl;

    // Named without an "is" prefix on purpose: Lombok special-cases is-prefixed booleans
    // (generates isPrivate()/setPrivate(), not isIsPrivate()), which silently breaks
    // MapStruct's property-name auto-matching against a DTO field actually named isPrivate.
    @Column(name = "is_private", nullable = false)
    private boolean privateProject = false;

    @Column(name = "case_study_challenge")
    private String caseStudyChallenge;

    @Column(name = "case_study_architecture_note")
    private String caseStudyArchitectureNote;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "case_study_key_areas", columnDefinition = "text[]", nullable = false)
    private List<String> caseStudyKeyAreas = new ArrayList<>();

    @Column(name = "case_study_diagram_key")
    private String caseStudyDiagramKey;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("displayOrder ASC")
    private List<ProjectHighlight> highlights = new ArrayList<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("displayOrder ASC")
    private List<ProjectImage> images = new ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "project_technologies",
        joinColumns = @JoinColumn(name = "project_id"),
        inverseJoinColumns = @JoinColumn(name = "technology_id")
    )
    private Set<Technology> technologies = new LinkedHashSet<>();

    public void addHighlight(ProjectHighlight highlight) {
        highlight.setProject(this);
        highlights.add(highlight);
    }

    public void removeHighlight(ProjectHighlight highlight) {
        highlights.remove(highlight);
    }

    public void addImage(ProjectImage image) {
        image.setProject(this);
        images.add(image);
    }

    public void removeImage(ProjectImage image) {
        images.remove(image);
    }
}
