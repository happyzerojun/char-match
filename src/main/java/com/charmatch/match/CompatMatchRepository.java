package com.charmatch.match;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompatMatchRepository extends JpaRepository<CompatMatch, String> {
    /** 두 결과를 한 번에 가져와 N+1 지연 로딩을 피한다. */
    @EntityGraph(attributePaths = {"inviter", "invitee"})
    Optional<CompatMatch> findWithResultsById(String id);
}
