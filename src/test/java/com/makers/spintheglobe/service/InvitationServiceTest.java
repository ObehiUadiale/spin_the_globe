package com.makers.spintheglobe.service;

import com.makers.spintheglobe.model.User;
import com.makers.spintheglobe.model.group.GroupInvitation;
import com.makers.spintheglobe.model.group.GroupMember;
import com.makers.spintheglobe.model.group.TripGroup;
import com.makers.spintheglobe.repository.UserRepository;
import com.makers.spintheglobe.repository.group.GroupInvitationRepository;
import com.makers.spintheglobe.repository.group.GroupMemberRepository;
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

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvitationServiceTest {

    @Mock GroupInvitationRepository invitationRepository;
    @Mock GroupMemberRepository memberRepository;
    @Mock UserRepository userRepository;
    @InjectMocks InvitationService invitationService;

    private User sam;   // owner
    private User jo;    // friend with an account
    private User alex;  // someone else
    private TripGroup summerTrip;

    @BeforeEach
    void setUp() {
        sam = new User("sam@example.com", true);
        sam.setId(1L);
        jo = new User("jo@example.com", true);
        jo.setId(2L);
        alex = new User("alex@example.com", true);
        alex.setId(3L);

        summerTrip = new TripGroup();
        summerTrip.setId(10L);
        summerTrip.setName("Summer trip");
        summerTrip.setOwner(sam);
    }

    // ---------- sendInvite ----------

    @Test
    void ownerCanInviteSomeoneWithAnAccount() {
        when(userRepository.findUserByUsername("jo@example.com")).thenReturn(Optional.of(jo));
        when(memberRepository.findByGroupAndUserAndLeftAtIsNull(summerTrip, jo)).thenReturn(Optional.empty());
        when(invitationRepository.existsByGroupAndInviteeAndStatus(summerTrip, jo, "PENDING")).thenReturn(false);

        String error = invitationService.sendInvite(summerTrip, sam, "jo@example.com");

        assertThat(error).isNull();
        ArgumentCaptor<GroupInvitation> saved = ArgumentCaptor.forClass(GroupInvitation.class);
        verify(invitationRepository).save(saved.capture());
        assertThat(saved.getValue().getGroup()).isEqualTo(summerTrip);
        assertThat(saved.getValue().getInviter()).isEqualTo(sam);
        assertThat(saved.getValue().getInvitee()).isEqualTo(jo);
        assertThat(saved.getValue().getStatus()).isEqualTo("PENDING");
    }

    @Test
    void trimsSpacesAroundTheEmail() {
        when(userRepository.findUserByUsername("jo@example.com")).thenReturn(Optional.of(jo));
        when(memberRepository.findByGroupAndUserAndLeftAtIsNull(summerTrip, jo)).thenReturn(Optional.empty());

        String error = invitationService.sendInvite(summerTrip, sam, "  jo@example.com  ");

        assertThat(error).isNull();
        verify(invitationRepository).save(any(GroupInvitation.class));
    }

    @Test
    void onlyTheOwnerCanInvite() {
        assertStatus(() -> invitationService.sendInvite(summerTrip, jo, "alex@example.com"),
                HttpStatus.FORBIDDEN);
        verify(invitationRepository, never()).save(any());
    }

    @Test
    void blankEmailGivesAnError() {
        assertThat(invitationService.sendInvite(summerTrip, sam, "   "))
                .isEqualTo("Enter an email address.");
        verify(invitationRepository, never()).save(any());
    }

    @Test
    void emailWithNoAccountGivesAnError() {
        when(userRepository.findUserByUsername("nobody@example.com")).thenReturn(Optional.empty());

        assertThat(invitationService.sendInvite(summerTrip, sam, "nobody@example.com"))
                .isEqualTo("No one with that email has a Spin the Globe account yet.");
        verify(invitationRepository, never()).save(any());
    }

    @Test
    void cannotInviteYourself() {
        when(userRepository.findUserByUsername("sam@example.com")).thenReturn(Optional.of(sam));

        assertThat(invitationService.sendInvite(summerTrip, sam, "sam@example.com"))
                .isEqualTo("You can't invite yourself.");
        verify(invitationRepository, never()).save(any());
    }

    @Test
    void cannotInviteSomeoneAlreadyInTheGroup() {
        when(userRepository.findUserByUsername("jo@example.com")).thenReturn(Optional.of(jo));
        when(memberRepository.findByGroupAndUserAndLeftAtIsNull(summerTrip, jo))
                .thenReturn(Optional.of(new GroupMember()));

        assertThat(invitationService.sendInvite(summerTrip, sam, "jo@example.com"))
                .isEqualTo("They're already in this group.");
        verify(invitationRepository, never()).save(any());
    }

    @Test
    void cannotInviteTheSamePersonTwice() {
        when(userRepository.findUserByUsername("jo@example.com")).thenReturn(Optional.of(jo));
        when(memberRepository.findByGroupAndUserAndLeftAtIsNull(summerTrip, jo)).thenReturn(Optional.empty());
        when(invitationRepository.existsByGroupAndInviteeAndStatus(summerTrip, jo, "PENDING")).thenReturn(true);

        assertThat(invitationService.sendInvite(summerTrip, sam, "jo@example.com"))
                .isEqualTo("They've already been invited.");
        verify(invitationRepository, never()).save(any());
    }

    // ---------- reading invites ----------

    @Test
    void getsPendingInvitesForAUser() {
        GroupInvitation invite = pendingInviteFor(jo);
        when(invitationRepository.findByInviteeAndStatus(jo, "PENDING")).thenReturn(List.of(invite));

        assertThat(invitationService.getPendingForUser(jo)).containsExactly(invite);
    }

    @Test
    void getsPendingInvitesForAGroup() {
        GroupInvitation invite = pendingInviteFor(jo);
        when(invitationRepository.findByGroupAndStatus(summerTrip, "PENDING")).thenReturn(List.of(invite));

        assertThat(invitationService.getPendingForGroup(summerTrip)).containsExactly(invite);
    }

    @Test
    void countsPendingInvites() {
        when(invitationRepository.countByInviteeAndStatus(jo, "PENDING")).thenReturn(2L);

        assertThat(invitationService.countPending(jo)).isEqualTo(2L);
    }

    // ---------- accept ----------

    @Test
    void acceptingMarksInviteAcceptedAndJoinsTheGroup() {
        GroupInvitation invite = pendingInviteFor(jo);
        when(invitationRepository.findById(5L)).thenReturn(Optional.of(invite));

        Long groupId = invitationService.accept(5L, jo);

        assertThat(groupId).isEqualTo(10L);
        assertThat(invite.getStatus()).isEqualTo("ACCEPTED");
        assertThat(invite.getRespondedAt()).isNotNull();
        verify(invitationRepository).save(invite);

        ArgumentCaptor<GroupMember> membership = ArgumentCaptor.forClass(GroupMember.class);
        verify(memberRepository).save(membership.capture());
        assertThat(membership.getValue().getGroup()).isEqualTo(summerTrip);
        assertThat(membership.getValue().getUser()).isEqualTo(jo);
        assertThat(membership.getValue().getRole()).isEqualTo("MEMBER");
    }

    @Test
    void cannotAcceptSomeoneElsesInvite() {
        when(invitationRepository.findById(5L)).thenReturn(Optional.of(pendingInviteFor(jo)));

        assertStatus(() -> invitationService.accept(5L, alex), HttpStatus.NOT_FOUND);
        verify(memberRepository, never()).save(any());
    }

    @Test
    void cannotAcceptAnInviteThatWasAlreadyDeclined() {
        GroupInvitation invite = pendingInviteFor(jo);
        invite.setStatus("DECLINED");
        when(invitationRepository.findById(5L)).thenReturn(Optional.of(invite));

        assertStatus(() -> invitationService.accept(5L, jo), HttpStatus.NOT_FOUND);
        verify(memberRepository, never()).save(any());
    }

    @Test
    void acceptingAMissingInviteIs404() {
        when(invitationRepository.findById(99L)).thenReturn(Optional.empty());

        assertStatus(() -> invitationService.accept(99L, jo), HttpStatus.NOT_FOUND);
    }

    // ---------- decline ----------

    @Test
    void decliningMarksInviteDeclinedAndDoesNotJoin() {
        GroupInvitation invite = pendingInviteFor(jo);
        when(invitationRepository.findById(5L)).thenReturn(Optional.of(invite));

        invitationService.decline(5L, jo);

        assertThat(invite.getStatus()).isEqualTo("DECLINED");
        assertThat(invite.getRespondedAt()).isNotNull();
        verify(invitationRepository).save(invite);
        verify(memberRepository, never()).save(any());
    }

    @Test
    void cannotDeclineSomeoneElsesInvite() {
        when(invitationRepository.findById(5L)).thenReturn(Optional.of(pendingInviteFor(jo)));

        assertStatus(() -> invitationService.decline(5L, alex), HttpStatus.NOT_FOUND);
        verify(invitationRepository, never()).save(any());
    }

    // ---------- helpers ----------

    private GroupInvitation pendingInviteFor(User invitee) {
        GroupInvitation invite = new GroupInvitation();
        invite.setId(5L);
        invite.setGroup(summerTrip);
        invite.setInviter(sam);
        invite.setInvitee(invitee);
        invite.setStatus("PENDING");
        return invite;
    }

    private void assertStatus(ThrowingCallable call, HttpStatus expected) {
        assertThatThrownBy(call)
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode()).isEqualTo(expected));
    }
}