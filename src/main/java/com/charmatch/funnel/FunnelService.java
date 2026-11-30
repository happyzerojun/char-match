package com.charmatch.funnel;

import java.time.Clock;
import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FunnelService {
    private final FunnelEventRepository events;
    private final Clock clock;

    public FunnelService(FunnelEventRepository events, Clock clock) {
        this.events = events;
        this.clock = clock;
    }

    /** 호출한 쪽 트랜잭션에 참여한다. 본 작업이 롤백되면 이벤트도 함께 롤백돼 숫자가 부풀지 않는다. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void record(EventType type, String refId) {
        events.save(new FunnelEvent(type, refId, Instant.now(clock)));
    }

    @Transactional(readOnly = true)
    public Map<EventType, Long> counts() {
        Map<EventType, Long> map = new EnumMap<>(EventType.class);
        for (EventType t : EventType.values()) map.put(t, events.countByType(t));
        return map;
    }
}
