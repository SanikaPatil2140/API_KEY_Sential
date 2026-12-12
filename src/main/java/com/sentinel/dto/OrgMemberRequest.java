package com.sentinel.dto;

import com.sentinel.entity.enums.MemberRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class OrgMemberRequest {

    @NotBlank(message = "Username or email is required")
    private String usernameOrEmail;

    @NotNull(message = "Member role is required")
    private MemberRole role = MemberRole.MEMBER;

    public OrgMemberRequest() {
    }

    public OrgMemberRequest(String usernameOrEmail, MemberRole role) {
        this.usernameOrEmail = usernameOrEmail;
        this.role = role != null ? role : MemberRole.MEMBER;
    }

    public String getUsernameOrEmail() {
        return usernameOrEmail;
    }

    public void setUsernameOrEmail(String usernameOrEmail) {
        this.usernameOrEmail = usernameOrEmail;
    }

    public MemberRole getRole() {
        return role;
    }

    public void setRole(MemberRole role) {
        this.role = role;
    }
}

