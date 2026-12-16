package com.makers.spintheglobe.service.group;

import com.makers.spintheglobe.model.group.GroupMember;
import com.makers.spintheglobe.model.group.TripGroup;
import com.makers.spintheglobe.model.User;
import com.makers.spintheglobe.repository.group.GroupMemberRepository;
import com.makers.spintheglobe.repository.group.TripGroupRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GroupService {
    private final TripGroupRepository groupRepository;
    private final GroupMemberRepository memberRepository;

    public GroupService(TripGroupRepository groupRepository, GroupMemberRepository memberRepository) {
        this.groupRepository = groupRepository;
        this.memberRepository = memberRepository;
    }

    @Transactional // means that the group and the owners membership are saved together, or not at all
    public TripGroup createGroup(String name, User owner) {
        TripGroup group = new TripGroup();
        group.setName(name.trim());
        group.setOwner(owner);
        groupRepository.save(group);

        GroupMember membership = new GroupMember();
        membership.setGroup(group);
        membership.setUser(owner);
        membership.setRole("OWNER");
        memberRepository.save(membership);

        return group;
    }

    public List<TripGroup> getMyGroups(User user) {
        return memberRepository.findByUserAndLeftAtIsNull(user).stream()
                .map(GroupMember::getGroup)
                .toList();
    }

    public TripGroup getGroupForMember(Long groupId, User user) {
        TripGroup group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        memberRepository.findByGroupAndUserAndLeftAtIsNull(group, user)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return group;
    }

    public List<GroupMember> getActiveMembers(TripGroup group) {
        return memberRepository.findByGroupAndLeftAtIsNull(group);
    }

    @Transactional
    public void leaveGroup(Long groupId, User user) {
        TripGroup group = getGroupForMember(groupId, user);
        if (group.getOwner().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The owner can't leave their own group");
        }
        GroupMember membership = memberRepository.findByGroupAndUserAndLeftAtIsNull(group, user).orElseThrow();
        membership.setLeftAt(LocalDateTime.now());
        memberRepository.save(membership);
    }
}