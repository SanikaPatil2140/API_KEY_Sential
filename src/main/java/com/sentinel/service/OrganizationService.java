package com.sentinel.service;

import com.sentinel.dto.*;
import com.sentinel.entity.ApiKey;
import com.sentinel.entity.Organization;
import com.sentinel.entity.OrganizationMember;
import com.sentinel.entity.User;
import com.sentinel.entity.enums.KeyStatus;
import com.sentinel.entity.enums.MemberRole;
import com.sentinel.entity.enums.MemberStatus;
import com.sentinel.entity.enums.Role;
import com.sentinel.exception.DuplicateResourceException;
import com.sentinel.exception.ResourceNotFoundException;
import com.sentinel.exception.UnauthorizedAccessException;
import com.sentinel.repository.ApiKeyRepository;
import com.sentinel.repository.OrganizationMemberRepository;
import com.sentinel.repository.OrganizationRepository;
import com.sentinel.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrganizationService {

    private static final Logger log = LoggerFactory.getLogger(OrganizationService.class);

    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository memberRepository;
    private final UserRepository userRepository;
    private final ApiKeyRepository apiKeyRepository;
    private final ApiKeyService apiKeyService;
    private final AuthService authService;

    public OrganizationService(OrganizationRepository organizationRepository,
                               OrganizationMemberRepository memberRepository,
                               UserRepository userRepository,
                               ApiKeyRepository apiKeyRepository,
                               ApiKeyService apiKeyService,
                               AuthService authService) {
        this.organizationRepository = organizationRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
        this.apiKeyRepository = apiKeyRepository;
        this.apiKeyService = apiKeyService;
        this.authService = authService;
    }

    @Transactional
    public OrganizationResponse createOrganization(OrganizationRequest request) {
        User currentUser = authService.getCurrentAuthenticatedUser();

        // If user was a standard user, elevate to ROLE_ORG_ADMIN upon creating an organization
        if (currentUser.getRole() == Role.ROLE_USER) {
            currentUser.setRole(Role.ROLE_ORG_ADMIN);
            userRepository.save(currentUser);
        }

        Organization org = new Organization(
                request.getName().trim(),
                request.getDescription() != null ? request.getDescription().trim() : null,
                currentUser
        );
        Organization savedOrg = organizationRepository.save(org);

        // Creator is automatically registered as ADMIN member
        OrganizationMember creatorMembership = new OrganizationMember(
                savedOrg,
                currentUser,
                MemberRole.ADMIN,
                MemberStatus.ACTIVE
        );
        memberRepository.save(creatorMembership);

        log.info("Created organization '{}' (ID: {}) by user '{}'", savedOrg.getName(), savedOrg.getId(), currentUser.getUsername());

        return new OrganizationResponse(
                savedOrg.getId(),
                savedOrg.getName(),
                savedOrg.getDescription(),
                currentUser.getId(),
                currentUser.getFullName(),
                1,
                0,
                "ADMIN",
                savedOrg.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public List<OrganizationResponse> getUserOrganizations() {
        User currentUser = authService.getCurrentAuthenticatedUser();
        List<OrganizationMember> memberships = memberRepository.findByUserId(currentUser.getId());

        return memberships.stream()
                .filter(m -> m.getStatus() == MemberStatus.ACTIVE)
                .map(m -> {
                    Organization org = m.getOrganization();
                    int memberCount = memberRepository.findByOrganizationId(org.getId()).size();
                    int keyCount = apiKeyRepository.findByOrganizationId(org.getId()).size();
                    return new OrganizationResponse(
                            org.getId(),
                            org.getName(),
                            org.getDescription(),
                            org.getCreatedBy().getId(),
                            org.getCreatedBy().getFullName(),
                            memberCount,
                            keyCount,
                            m.getRole().name(),
                            org.getCreatedAt()
                    );
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrganizationResponse getOrganizationById(Long orgId) {
        Organization org = verifyAndGetOrganizationMembership(orgId).getOrganization();
        OrganizationMember membership = verifyAndGetOrganizationMembership(orgId);
        int memberCount = memberRepository.findByOrganizationId(orgId).size();
        int keyCount = apiKeyRepository.findByOrganizationId(orgId).size();

        return new OrganizationResponse(
                org.getId(),
                org.getName(),
                org.getDescription(),
                org.getCreatedBy().getId(),
                org.getCreatedBy().getFullName(),
                memberCount,
                keyCount,
                membership.getRole().name(),
                org.getCreatedAt()
        );
    }

    @Transactional
    public OrgMemberResponse addMember(Long orgId, OrgMemberRequest request) {
        verifyAdminAccess(orgId);
        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found with ID: " + orgId));

        String identifier = request.getUsernameOrEmail().trim();
        User targetUser = userRepository.findByUsername(identifier)
                .or(() -> userRepository.findByEmail(identifier))
                .orElseThrow(() -> new ResourceNotFoundException("No user found with username or email: " + identifier));

        if (memberRepository.existsByOrganizationIdAndUserId(orgId, targetUser.getId())) {
            throw new DuplicateResourceException("User '" + identifier + "' is already a member of " + org.getName());
        }

        OrganizationMember member = new OrganizationMember(
                org,
                targetUser,
                request.getRole() != null ? request.getRole() : MemberRole.MEMBER,
                MemberStatus.ACTIVE
        );
        OrganizationMember saved = memberRepository.save(member);

        log.info("Added user '{}' to organization '{}' with role {}", targetUser.getUsername(), org.getName(), saved.getRole());

        return mapToMemberResponse(saved);
    }

    @Transactional
    public void removeMember(Long orgId, Long memberUserId) {
        verifyAdminAccess(orgId);
        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found with ID: " + orgId));

        if (Objects.equals(org.getCreatedBy().getId(), memberUserId)) {
            throw new IllegalArgumentException("Cannot remove the original creator/owner of the organization");
        }

        OrganizationMember member = memberRepository.findByOrganizationIdAndUserId(orgId, memberUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Member record not found in organization"));

        memberRepository.delete(member);
        log.info("Removed user ID #{} from organization '{}'", memberUserId, org.getName());
    }

    @Transactional(readOnly = true)
    public List<OrgMemberResponse> getOrganizationMembers(Long orgId) {
        verifyAndGetOrganizationMembership(orgId);
        List<OrganizationMember> members = memberRepository.findByOrganizationId(orgId);
        return members.stream().map(this::mapToMemberResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ApiKeyResponse> getOrganizationKeys(Long orgId) {
        verifyAndGetOrganizationMembership(orgId);
        List<ApiKey> keys = apiKeyRepository.findByOrganizationId(orgId);
        return keys.stream().map(apiKeyService::mapToResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrganizationDashboardResponse getOrganizationDashboard(Long orgId) {
        OrganizationMember membership = verifyAndGetOrganizationMembership(orgId);
        Organization org = membership.getOrganization();

        List<ApiKey> keys = apiKeyRepository.findByOrganizationId(orgId);
        List<OrganizationMember> members = memberRepository.findByOrganizationId(orgId);

        long totalKeys = keys.size();
        long activeKeys = 0;
        long expiringSoonKeys = 0;
        long warningKeys = 0;
        long criticalKeys = 0;
        long expiredKeys = 0;

        List<ApiKeyResponse> keyResponses = new ArrayList<>();
        for (ApiKey key : keys) {
            ApiKeyResponse response = apiKeyService.mapToResponse(key);
            keyResponses.add(response);

            switch (response.getStatus()) {
                case ACTIVE -> activeKeys++;
                case EXPIRING_SOON -> expiringSoonKeys++;
                case WARNING -> warningKeys++;
                case CRITICAL -> criticalKeys++;
                case EXPIRED -> expiredKeys++;
            }
        }

        List<OrgMemberResponse> memberResponses = members.stream()
                .map(this::mapToMemberResponse)
                .collect(Collectors.toList());

        return new OrganizationDashboardResponse(
                org.getId(),
                org.getName(),
                org.getDescription(),
                membership.getRole().name(),
                totalKeys,
                activeKeys,
                expiringSoonKeys,
                warningKeys,
                criticalKeys,
                expiredKeys,
                keyResponses,
                memberResponses
        );
    }

    private OrganizationMember verifyAndGetOrganizationMembership(Long orgId) {
        User currentUser = authService.getCurrentAuthenticatedUser();
        return memberRepository.findByOrganizationIdAndUserId(orgId, currentUser.getId())
                .orElseThrow(() -> new UnauthorizedAccessException("You are not a member of organization #" + orgId));
    }

    private void verifyAdminAccess(Long orgId) {
        OrganizationMember membership = verifyAndGetOrganizationMembership(orgId);
        if (membership.getRole() != MemberRole.ADMIN) {
            throw new UnauthorizedAccessException("Only organization Administrators can manage members");
        }
    }

    private OrgMemberResponse mapToMemberResponse(OrganizationMember m) {
        return new OrgMemberResponse(
                m.getId(),
                m.getOrganization().getId(),
                m.getUser().getId(),
                m.getUser().getUsername(),
                m.getUser().getEmail(),
                m.getUser().getFullName(),
                m.getRole(),
                m.getStatus(),
                m.getCreatedAt()
        );
    }
}

