package com.makers.spintheglobe.service;

import com.makers.spintheglobe.model.User;
import com.makers.spintheglobe.model.group.GroupInvitation;
import com.makers.spintheglobe.model.group.GroupMember;
import com.makers.spintheglobe.model.group.TripGroup;
import com.makers.spintheglobe.repository.UserRepository;
import com.makers.spintheglobe.repository.group.GroupInvitationRepository;
import com.makers.spintheglobe.repository.group.GroupMemberRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InvitationService {
    private final GroupInvitationRepository invitationRepository;
    private final GroupMemberRepository memberRepository;
    private final UserRepository userRepository;

    public InvitationService(GroupInvitationRepository invitationRepository,
                             GroupMemberRepository memberRepository,
                             UserRepository userRepository) {
        this.invitationRepository = invitationRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
    }

    /** Returns an error message, or null if the invite was sent. */
    @Transactional
    public String sendInvite(TripGroup group, User inviter, String email) {
        if (!group.getOwner().getId().equals(inviter.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        if (email == null || email.isBlank()) {
            return "Enter an email address.";
        }

        Optional<User> found = userRepository.findUserByUsername(email.trim());
        if (found.isEmpty()) {
            return "No one with that email has a Spin the Globe account yet.";
        }
        User invitee = found.get();

        if (invitee.getId().equals(inviter.getId())) {
            return "You can't invite yourself.";
        }
        if (memberRepository.findByGroupAndUserAndLeftAtIsNull(group, invitee).isPresent()) {
            return "They're already in this group.";
        }
        if (invitationRepository.existsByGroupAndInviteeAndStatus(group, invitee, "PENDING")) {
            return "They've already been invited.";
        }

        GroupInvitation invite = new GroupInvitation();
        invite.setGroup(group);
        invite.setInviter(inviter);
        invite.setInvitee(invitee);
        invite.setStatus("PENDING");
        invitationRepository.save(invite);
        return null;
    }

    public List<GroupInvitation> getPendingForUser(User user) {
        return invitationRepository.findByInviteeAndStatus(user, "PENDING");
    }

    public List<GroupInvitation> getPendingForGroup(TripGroup group) {
        return invitationRepository.findByGroupAndStatus(group, "PENDING");
    }

    public long countPending(User user) {
        return invitationRepository.countByInviteeAndStatus(user, "PENDING");
    }

    /** Accepts the invite and returns the group's ID. */
    @Transactional
    public Long accept(Long inviteId, User user) {
        GroupInvitation invite = getOwnPendingInvite(inviteId, user);
        invite.setStatus("ACCEPTED");
        invite.setRespondedAt(LocalDateTime.now());
        invitationRepository.save(invite);

        GroupMember membership = new GroupMember();
        membership.setGroup(invite.getGroup());
        membership.setUser(user);
        membership.setRole("MEMBER");
        memberRepository.save(membership);

        return invite.getGroup().getId();
    }

    @Transactional
    public void decline(Long inviteId, User user) {
        GroupInvitation invite = getOwnPendingInvite(inviteId, user);
        invite.setStatus("DECLINED");
        invite.setRespondedAt(LocalDateTime.now());
        invitationRepository.save(invite);
    }

    /** Only the invited person can respond, and only to a pending invite. */
    private GroupInvitation getOwnPendingInvite(Long inviteId, User user) {
        GroupInvitation invite = invitationRepository.findById(inviteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!invite.getInvitee().getId().equals(user.getId()) || !"PENDING".equals(invite.getStatus())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return invite;
    }
}