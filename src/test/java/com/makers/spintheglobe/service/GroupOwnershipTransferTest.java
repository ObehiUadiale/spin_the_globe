package com.makers.spintheglobe.service;

import com.makers.spintheglobe.model.User;
import com.makers.spintheglobe.model.group.GroupMember;
import com.makers.spintheglobe.model.group.GroupOwnershipTransfer;
import com.makers.spintheglobe.model.group.TripGroup;
import com.makers.spintheglobe.repository.group.GroupMemberRepository;
import com.makers.spintheglobe.repository.group.GroupOwnershipTransferRepository;
import com.makers.spintheglobe.repository.group.TripGroupRepository;
import com.makers.spintheglobe.service.group.GroupService;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GroupOwnershipTransferTest {

    @Mock TripGroupRepository groupRepository;
    @Mock GroupMemberRepository memberRepository;
    @Mock GroupOwnershipTransferRepository transferRepository;
    @InjectMocks GroupService groupService;

    private User sam;   // owner
    private User jo;    // member
    private TripGroup trip;
    private GroupMember samMembership;
    private GroupMember joMembership;

    @BeforeEach
    void setUp() {
        sam = new User("sam@example.com", true);
        sam.setId(1L);
        jo = new User("jo@example.com", true);
        jo.setId(2L);

        trip = new TripGroup();
        trip.setId(10L);
        trip.setOwner(sam);

        samMembership = membership(sam, "OWNER");
        joMembership = membership(jo, "MEMBER");

        when(groupRepository.findById(10L)).thenReturn(Optional.of(trip));
    }

    @Test
    void ownerCanHandOverToAMember() {
        when(memberRepository.findByGroupAndUserAndLeftAtIsNull(trip, sam)).thenReturn(Optional.of(samMembership));
        when(memberRepository.findByGroupAndUser_IdAndLeftAtIsNull(trip, 2L)).thenReturn(Optional.of(joMembership));

        groupService.transferOwnership(10L, sam, 2L);

        assertThat(trip.getOwner()).isEqualTo(jo);
        assertThat(joMembership.getRole()).isEqualTo("OWNER");
        assertThat(samMembership.getRole()).isEqualTo("MEMBER");

        ArgumentCaptor<GroupOwnershipTransfer> saved = ArgumentCaptor.forClass(GroupOwnershipTransfer.class);
        verify(transferRepository).save(saved.capture());
        assertThat(saved.getValue().getFromUser()).isEqualTo(sam);
        assertThat(saved.getValue().getToUser()).isEqualTo(jo);
    }

    @Test
    void nonOwnerGets403() {
        when(memberRepository.findByGroupAndUserAndLeftAtIsNull(trip, jo)).thenReturn(Optional.of(joMembership));

        assertStatus(() -> groupService.transferOwnership(10L, jo, 1L), HttpStatus.FORBIDDEN);
        verify(transferRepository, never()).save(any());
    }

    @Test
    void cannotTransferToSomeoneNotInTheGroup() {
        when(memberRepository.findByGroupAndUserAndLeftAtIsNull(trip, sam)).thenReturn(Optional.of(samMembership));
        when(memberRepository.findByGroupAndUser_IdAndLeftAtIsNull(trip, 99L)).thenReturn(Optional.empty());

        assertStatus(() -> groupService.transferOwnership(10L, sam, 99L), HttpStatus.NOT_FOUND);
        assertThat(trip.getOwner()).isEqualTo(sam);
        verify(transferRepository, never()).save(any());
    }

    @Test
    void cannotTransferToYourself() {
        when(memberRepository.findByGroupAndUserAndLeftAtIsNull(trip, sam)).thenReturn(Optional.of(samMembership));

        assertStatus(() -> groupService.transferOwnership(10L, sam, 1L), HttpStatus.BAD_REQUEST);
    }

    @Test
    void oldOwnerCanLeaveAfterTransfer() {
        when(memberRepository.findByGroupAndUserAndLeftAtIsNull(trip, sam)).thenReturn(Optional.of(samMembership));
        when(memberRepository.findByGroupAndUser_IdAndLeftAtIsNull(trip, 2L)).thenReturn(Optional.of(joMembership));

        groupService.transferOwnership(10L, sam, 2L);
        groupService.leaveGroup(10L, sam);

        assertThat(samMembership.getLeftAt()).isNotNull();
    }

    @Test
    void newOwnerCannotLeaveAfterTransfer() {
        when(memberRepository.findByGroupAndUserAndLeftAtIsNull(trip, sam)).thenReturn(Optional.of(samMembership));
        when(memberRepository.findByGroupAndUser_IdAndLeftAtIsNull(trip, 2L)).thenReturn(Optional.of(joMembership));
        when(memberRepository.findByGroupAndUserAndLeftAtIsNull(trip, jo)).thenReturn(Optional.of(joMembership));

        groupService.transferOwnership(10L, sam, 2L);

        assertStatus(() -> groupService.leaveGroup(10L, jo), HttpStatus.BAD_REQUEST);
    }

    private GroupMember membership(User user, String role) {
        GroupMember m = new GroupMember();
        m.setGroup(trip);
        m.setUser(user);
        m.setRole(role);
        return m;
    }

    private void assertStatus(ThrowingCallable call, HttpStatus expected) {
        assertThatThrownBy(call)
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode()).isEqualTo(expected));
    }
}