package com.makers.spintheglobe.repository.group;

import com.makers.spintheglobe.model.group.GroupOwnershipTransfer;
import com.makers.spintheglobe.model.group.TripGroup;
import java.util.List;
import org.springframework.data.repository.CrudRepository;

public interface GroupOwnershipTransferRepository extends CrudRepository<GroupOwnershipTransfer, Long> {
    List<GroupOwnershipTransfer> findByGroupOrderByTransferredAtDesc(TripGroup group); // for the activity feed later
}