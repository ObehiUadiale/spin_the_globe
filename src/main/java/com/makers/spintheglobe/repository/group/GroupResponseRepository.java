package com.makers.spintheglobe.repository.group;

import com.makers.spintheglobe.model.User;
import com.makers.spintheglobe.model.group.GroupResponse;
import com.makers.spintheglobe.model.group.TripGroup;
import java.util.List;
import java.util.Optional;
import org.springframework.data.repository.CrudRepository;

public interface GroupResponseRepository extends CrudRepository<GroupResponse, Long> {
    Optional<GroupResponse> findByGroupAndUser(TripGroup group, User user);
    List<GroupResponse> findByGroup(TripGroup group);
}