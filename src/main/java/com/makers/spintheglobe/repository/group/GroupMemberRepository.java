package com.makers.spintheglobe.repository.group;

import com.makers.spintheglobe.model.group.GroupMember;
import com.makers.spintheglobe.model.group.TripGroup;
import com.makers.spintheglobe.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.repository.CrudRepository;

public interface GroupMemberRepository extends CrudRepository<GroupMember, Long> {
    List<GroupMember> findByUserAndLeftAtIsNull(User user);
    List<GroupMember> findByGroupAndLeftAtIsNull(TripGroup group);
    Optional<GroupMember> findByGroupAndUserAndLeftAtIsNull(TripGroup group, User user);
    // LeftAtIsNull just means they are in the group
    Optional<GroupMember> findByGroupAndUser_IdAndLeftAtIsNull(TripGroup group, Long userId);
}