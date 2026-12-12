package com.sentinel.service;

import com.sentinel.dto.OrgMemberRequest;
import com.sentinel.dto.OrgMemberResponse;
import com.sentinel.dto.OrganizationRequest;
import com.sentinel.dto.OrganizationResponse;
import com.sentinel.entity.Organization;
import com.sentinel.entity.OrganizationMember;
import com.sentinel.entity.User;
import com.sentinel.entity.enums.MemberRole;
import com.sentinel.entity.enums.MemberStatus;
import com.sentinel.entity.enums.Role;
import com.sentinel.exception.DuplicateResourceException;
import com.sentinel.exception.UnauthorizedAccessException;
import com.sentinel.repository.ApiKeyRepository;
import com.sentinel.repository.OrganizationMemberRepository;
import com.sentinel.repository.OrganizationRepository;
import com.sentinel.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrganizationServiceTest {

    @Mock
    private OrganizationRepository organizationRepository;

    @Mock
    private OrganizationMemberRepository memberRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ApiKeyRepository apiKeyRepository;

    @Mock
    private ApiKeyService apiKeyService;

    @Mock
    private AuthService authService;

    @InjectMocks
    private OrganizationService organizationService;

    private User creatorUser;
    private User inviteeUser;
    private Organization sampleOrg;

    @BeforeEach
    void setUp() {
        creatorUser = new User("orgAdmin", "admin@sentinel.com", "pass", "Org Admin", Role.ROLE_USER);
        creatorUser.setId(10L);

        inviteeUser = new User("collinDev", "collin@sentinel.com", "pass", "Collin Dev", Role.ROLE_USER);
        inviteeUser.setId(20L);

        sampleOrg = new Organization("Acme Corp", "Main engineering team", creatorUser);
        sampleOrg.setId(100L);
    }

    @Test
    @DisplayName("Should create organization, elevate creator to ROLE_ORG_ADMIN, and assign as ADMIN member")
    void createOrganization_Success() {
        when(authService.getCurrentAuthenticatedUser()).thenReturn(creatorUser);
        when(organizationRepository.save(any(Organization.class))).thenAnswer(i -> {
            Organization o = i.getArgument(0);
            o.setId(100L);
            return o;
        });

        OrganizationRequest request = new OrganizationRequest("Acme Corp", "Main engineering team");
        OrganizationResponse response = organizationService.createOrganization(request);

        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals("Acme Corp", response.getName());
        assertEquals("ADMIN", response.getCurrentUserRole());

        // Verify user role elevated to ROLE_ORG_ADMIN
        assertEquals(Role.ROLE_ORG_ADMIN, creatorUser.getRole());
        verify(userRepository).save(creatorUser);

        // Verify creator member record saved
        verify(memberRepository).save(argThat(m ->
                m.getUser().getId().equals(10L) &&
                m.getRole() == MemberRole.ADMIN &&
                m.getStatus() == MemberStatus.ACTIVE
        ));
    }

    @Test
    @DisplayName("Should successfully add a new member by email when requested by an admin")
    void addMember_Success() {
        OrganizationMember adminMembership = new OrganizationMember(sampleOrg, creatorUser, MemberRole.ADMIN, MemberStatus.ACTIVE);

        when(authService.getCurrentAuthenticatedUser()).thenReturn(creatorUser);
        when(memberRepository.findByOrganizationIdAndUserId(100L, 10L)).thenReturn(Optional.of(adminMembership));
        when(organizationRepository.findById(100L)).thenReturn(Optional.of(sampleOrg));
        when(userRepository.findByUsername("collin@sentinel.com")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("collin@sentinel.com")).thenReturn(Optional.of(inviteeUser));
        when(memberRepository.existsByOrganizationIdAndUserId(100L, 20L)).thenReturn(false);

        when(memberRepository.save(any(OrganizationMember.class))).thenAnswer(i -> {
            OrganizationMember m = i.getArgument(0);
            m.setId(555L);
            return m;
        });

        OrgMemberRequest request = new OrgMemberRequest("collin@sentinel.com", MemberRole.MEMBER);
        OrgMemberResponse response = organizationService.addMember(100L, request);

        assertNotNull(response);
        assertEquals(20L, response.getUserId());
        assertEquals("collinDev", response.getUsername());
        assertEquals(MemberRole.MEMBER, response.getRole());

        verify(memberRepository).save(any(OrganizationMember.class));
    }

    @Test
    @DisplayName("Should reject adding member if requester is only a regular MEMBER, not ADMIN")
    void addMember_NotAdmin_ThrowsUnauthorizedException() {
        User regularUser = new User("regularDev", "regular@sentinel.com", "pass", "Regular", Role.ROLE_USER);
        regularUser.setId(30L);

        OrganizationMember regularMembership = new OrganizationMember(sampleOrg, regularUser, MemberRole.MEMBER, MemberStatus.ACTIVE);

        when(authService.getCurrentAuthenticatedUser()).thenReturn(regularUser);
        when(memberRepository.findByOrganizationIdAndUserId(100L, 30L)).thenReturn(Optional.of(regularMembership));

        OrgMemberRequest request = new OrgMemberRequest("collin@sentinel.com", MemberRole.MEMBER);

        assertThrows(
                UnauthorizedAccessException.class,
                () -> organizationService.addMember(100L, request)
        );

        verify(memberRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException if user is already an organization member")
    void addMember_DuplicateMember_ThrowsDuplicateException() {
        OrganizationMember adminMembership = new OrganizationMember(sampleOrg, creatorUser, MemberRole.ADMIN, MemberStatus.ACTIVE);

        when(authService.getCurrentAuthenticatedUser()).thenReturn(creatorUser);
        when(memberRepository.findByOrganizationIdAndUserId(100L, 10L)).thenReturn(Optional.of(adminMembership));
        when(organizationRepository.findById(100L)).thenReturn(Optional.of(sampleOrg));
        when(userRepository.findByUsername("collinDev")).thenReturn(Optional.of(inviteeUser));
        when(memberRepository.existsByOrganizationIdAndUserId(100L, 20L)).thenReturn(true);

        OrgMemberRequest request = new OrgMemberRequest("collinDev", MemberRole.MEMBER);

        assertThrows(
                DuplicateResourceException.class,
                () -> organizationService.addMember(100L, request)
        );

        verify(memberRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should prevent removing the original creator of an organization")
    void removeMember_CannotRemoveCreator_ThrowsException() {
        OrganizationMember adminMembership = new OrganizationMember(sampleOrg, creatorUser, MemberRole.ADMIN, MemberStatus.ACTIVE);

        when(authService.getCurrentAuthenticatedUser()).thenReturn(creatorUser);
        when(memberRepository.findByOrganizationIdAndUserId(100L, 10L)).thenReturn(Optional.of(adminMembership));
        when(organizationRepository.findById(100L)).thenReturn(Optional.of(sampleOrg));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> organizationService.removeMember(100L, 10L) // trying to remove creator (id 10)
        );

        assertTrue(ex.getMessage().contains("Cannot remove the original creator/owner"));
        verify(memberRepository, never()).delete(any());
    }
}

