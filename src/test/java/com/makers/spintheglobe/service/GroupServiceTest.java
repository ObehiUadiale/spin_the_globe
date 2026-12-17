package com.makers.spintheglobe.service;

import com.makers.spintheglobe.model.User;
import com.makers.spintheglobe.model.group.GroupMember;
import com.makers.spintheglobe.model.group.TripGroup;
import com.makers.spintheglobe.repository.group.GroupMemberRepository;
import com.makers.spintheglobe.repository.group.TripGroupRepository;
import java.util.Optional;

import com.makers.spintheglobe.service.group.GroupService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GroupServiceTest {

    @Mock TripGroupRepository groupRepository;
    @Mock GroupMemberRepository memberRepository;
    @InjectMocks
    GroupService groupService;

    private User user(long id) {
        User u = new User("user" + id + "@example.com", true);
        u.setId(id);
        return u;
    }

    private TripGroup group(long id, User owner) {
        TripGroup g = new TripGroup();
        g.setId(id);
        g.setName("Summer trip");
        g.setOwner(owner);
        return g;
    }

    @Test
    void creatingAGroupMakesTheCreatorTheOwner() {
        User sam = user(1);

        TripGroup created = groupService.createGroup("  Summer trip  ", sam);

        assertThat(created.getName()).isEqualTo("Summer trip");   // trimmed
        assertThat(created.getOwner()).isEqualTo(sam);

        ArgumentCaptor<GroupMember> membership = ArgumentCaptor.forClass(GroupMember.class);
        verify(memberRepository).save(membership.capture());
        assertThat(membership.getValue().getUser()).isEqualTo(sam);
        assertThat(membership.getValue().getRole()).isEqualTo("OWNER");
    }

    @Test
    void membersCanSeeTheirGroup() {
        User sam = user(1);
        TripGroup trip = group(10, sam);
        when(groupRepository.findById(10L)).thenReturn(Optional.of(trip));
        when(memberRepository.findByGroupAndUserAndLeftAtIsNull(trip, sam))
                .thenReturn(Optional.of(new GroupMember()));

        assertThat(groupService.getGroupForMember(10L, sam)).isEqualTo(trip);
    }

    @Test
    void nonMembersGetA404() {
        User sam = user(1);
        User stranger = user(2);
        TripGroup trip = group(10, sam);
        when(groupRepository.findById(10L)).thenReturn(Optional.of(trip));
        when(memberRepository.findByGroupAndUserAndLeftAtIsNull(trip, stranger)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> groupService.getGroupForMember(10L, stranger))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void aGroupThatDoesNotExistGivesA404() {
        when(groupRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> groupService.getGroupForMember(99L, user(1)))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void theOwnerCannotLeaveTheirOwnGroup() {
        User sam = user(1);
        TripGroup trip = group(10, sam);
        when(groupRepository.findById(10L)).thenReturn(Optional.of(trip));
        when(memberRepository.findByGroupAndUserAndLeftAtIsNull(trip, sam))
                .thenReturn(Optional.of(new GroupMember()));

        assertThatThrownBy(() -> groupService.leaveGroup(10L, sam))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void aMemberLeavingSetsLeftAtInsteadOfDeleting() {
        User sam = user(1);
        User alex = user(2);
        TripGroup trip = group(10, sam);
        GroupMember alexMembership = new GroupMember();
        when(groupRepository.findById(10L)).thenReturn(Optional.of(trip));
        when(memberRepository.findByGroupAndUserAndLeftAtIsNull(trip, alex))
                .thenReturn(Optional.of(alexMembership));

        groupService.leaveGroup(10L, alex);

        assertThat(alexMembership.getLeftAt()).isNotNull();
        verify(memberRepository).save(alexMembership);
        verify(memberRepository, never()).delete(any());
    }
}