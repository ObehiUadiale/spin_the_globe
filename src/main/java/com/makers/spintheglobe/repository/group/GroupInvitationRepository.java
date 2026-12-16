package com.makers.spintheglobe.repository.group;

import com.makers.spintheglobe.model.User;
import com.makers.spintheglobe.model.group.GroupInvitation;
import com.makers.spintheglobe.model.group.TripGroup;
import java.util.List;
import org.springframework.data.repository.CrudRepository;

public interface GroupInvitationRepository extends CrudRepository<GroupInvitation, Long> {
    List<GroupInvitation> findByInviteeAndStatus(User invitee, String status);
    List<GroupInvitation> findByGroupAndStatus(TripGroup group, String status);
    boolean existsByGroupAndInviteeAndStatus(TripGroup group, User invitee, String status);
    long countByInviteeAndStatus(User invitee, String status);
}