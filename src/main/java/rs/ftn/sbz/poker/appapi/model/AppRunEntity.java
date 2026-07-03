package rs.ftn.sbz.poker.appapi.model;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "app_runs")
public class AppRunEntity {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "session_id", nullable = false, length = 36)
    private String sessionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "run_type", nullable = false, length = 20)
    private AppRunType runType;

    @Column(length = 160)
    private String label;

    @Lob
    @Column(name = "request_json", nullable = false)
    private String requestJson;

    @Lob
    @Column(name = "response_json", nullable = false)
    private String responseJson;

    @Lob
    @Column(name = "applied_templates_json", nullable = false)
    private String appliedTemplatesJson = "[]";

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public AppRunEntity() {
    }

    public AppRunEntity(String sessionId, AppRunType runType, String label,
                        String requestJson, String responseJson, String appliedTemplatesJson) {
        this.sessionId = sessionId;
        this.runType = runType;
        this.label = label;
        this.requestJson = requestJson;
        this.responseJson = responseJson;
        this.appliedTemplatesJson = appliedTemplatesJson;
    }

    @PrePersist
    void prePersist() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
        createdAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public AppRunType getRunType() {
        return runType;
    }

    public void setRunType(AppRunType runType) {
        this.runType = runType;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getRequestJson() {
        return requestJson;
    }

    public void setRequestJson(String requestJson) {
        this.requestJson = requestJson;
    }

    public String getResponseJson() {
        return responseJson;
    }

    public void setResponseJson(String responseJson) {
        this.responseJson = responseJson;
    }

    public String getAppliedTemplatesJson() {
        return appliedTemplatesJson;
    }

    public void setAppliedTemplatesJson(String appliedTemplatesJson) {
        this.appliedTemplatesJson = appliedTemplatesJson;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
