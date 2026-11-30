package com.charmatch.order;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DetailOrderRepository extends JpaRepository<DetailOrder, String> {
    @EntityGraph(attributePaths = {"match", "match.inviter", "match.invitee"})
    Optional<DetailOrder> findWithMatchById(String id);

    boolean existsByMatchIdAndStatus(String matchId, OrderStatus status);
}
