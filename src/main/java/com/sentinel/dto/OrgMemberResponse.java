package com.sentinel.dto;

import com.sentinel.entity.enums.MemberRole;
import com.sentinel.entity.enums.MemberStatus;

import java.time.LocalDateTime;

public class OrgMemberResponse {

    private Long id;
    private Long organizationId;
    private Long userId;
    private String username;
    private String email;
    private String fullName;
    private MemberRole role;
    private MemberStatus status;
    private LocalDateTime joinedAt;

    public OrgMemberResponse() {
    }

    public OrgMemberResponse(Long id, Long organizationId, Long userId, String username,
                             String email, String fullName, MemberRole role,
                             MemberStatus status, LocalDateTime joinedAt) {
        this.id = id;
        this.organizationId = organizationId;
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
        this.status = status;
        this.joinedAt = joinedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrganizationId() {
        return organizationId;
    }

    public void setOrganizationId(Long organizationId) {
        this.organizationId = organizationId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public MemberRole getRole() {
        return role;
    }

    public void setRole(MemberRole role) {
        this.role = role;
    }

    public MemberStatus getStatus() {
        return status;
    }

    public void setStatus(MemberStatus status) {
        this.status = status;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
}

