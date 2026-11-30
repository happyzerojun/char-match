package com.charmatch.web;

import com.charmatch.common.ApiException;
import com.charmatch.common.AppProperties;
import com.charmatch.funnel.EventType;
import com.charmatch.funnel.FunnelService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final FunnelService funnel;
    private final AppProperties props;

    public AdminController(FunnelService funnel, AppProperties props) {
        this.funnel = funnel;
        this.props = props;
    }

    @GetMapping("/stats")
    public Map<String, Object> stats(@RequestHeader(value = "X-Admin-Token", required = false) String token) {
        if (token == null || !MessageDigest.isEqual(
                token.getBytes(StandardCharsets.UTF_8), props.admin().token().getBytes(StandardCharsets.UTF_8))) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "관리자 토큰이 필요해요.");
        }
        Map<EventType, Long> c = funnel.counts();
        long completed = c.get(EventType.TEST_COMPLETED);
        long matches = c.get(EventType.MATCH_COMPLETED);
        long clicks = c.get(EventType.PAY_CLICKED);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("completed", completed);
        out.put("matches", matches);
        out.put("payClicks", clicks);
        out.put("paid", c.get(EventType.PAID));
        out.put("payClickRatePercent", matches == 0 ? 0.0 : Math.round(clicks * 1000.0 / matches) / 10.0);
        out.put("paymentMode", props.payment().mode().name());
        return out;
    }
}
