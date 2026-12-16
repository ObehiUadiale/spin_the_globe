package com.makers.spintheglobe.repository;

import com.makers.spintheglobe.model.Saves;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface SavesRepository extends CrudRepository<Saves, Long> {
    // retrieves entire saves list order by most recent
    List<Saves> findByUserIdOrderByCreatedAtDescIdDesc(Long userId);

    // retrieves one save while checking who made it
    Optional<Saves> findByIdAndUserId(Long id, Long userId);

    // checks whether a destination has already been saved by the user for buttons
    boolean existsByUserIdAndDestination_Id(Long userId, Long destinationId);
}
