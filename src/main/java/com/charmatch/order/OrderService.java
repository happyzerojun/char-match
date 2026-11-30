package com.charmatch.order;

import com.charmatch.common.ApiException;
import com.charmatch.common.AppProperties;
import com.charmatch.funnel.EventType;
import com.charmatch.funnel.FunnelService;
import com.charmatch.match.CompatMatch;
import com.charmatch.match.Compatibility;
import com.charmatch.match.MatchService;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final DetailOrderRepository orders;
    private final MatchService matches;
    private final PaymentGateway gateway;
    private final FunnelService funnel;
    private final AppProperties props;
    private final Clock clock;

    public OrderService(DetailOrderRepository orders, MatchService matches, PaymentGateway gateway,
                        FunnelService funnel, AppProperties props, Clock clock) {
        this.orders = orders;
        this.matches = matches;
        this.gateway = gateway;
        this.funnel = funnel;
        this.props = props;
        this.clock = clock;
    }

    /** 결제 버튼 클릭. FAKE_DOOR 모드면 클릭만 기록하고 주문은 만들지 않는다. */
    @Transactional
    public CheckoutResult checkout(String matchId) {
        CompatMatch match = matches.get(matchId);
        funnel.record(EventType.PAY_CLICKED, match.getId());
        if (props.payment().mode() == AppProperties.PaymentMode.FAKE_DOOR) {
            return CheckoutResult.fakeDoor();
        }
        DetailOrder order = orders.save(new DetailOrder(match, props.payment().amount(), Instant.now(clock)));
        return CheckoutResult.order(order);
    }

    /**
     * 승인. 낙관적 락 충돌(동시 승인)은 컨트롤러 어드바이스가 409로 바꾼다.
     * 외부 결제사 호출이 실패하면 예외로 트랜잭션 전체가 롤백돼 PENDING이 유지된다.
     */
    @Transactional
    public DetailOrder confirm(String orderId, String paymentKey, int amount) {
        DetailOrder order = find(orderId);
        if (!order.isPaid()) {
            gateway.confirm(paymentKey, orderId, amount);
        }
        boolean firstTime = order.markPaid(paymentKey, amount, Instant.now(clock));
        if (firstTime) funnel.record(EventType.PAID, order.getId());
        return order;
    }

    @Transactional(readOnly = true)
    public List<Compatibility.Section> detail(String orderId) {
        DetailOrder order = find(orderId);
        if (!order.isPaid()) {
            throw new ApiException(HttpStatus.PAYMENT_REQUIRED, "PAYMENT_REQUIRED", "결제 후에 볼 수 있어요.");
        }
        CompatMatch m = order.getMatch();
        return Compatibility.detail(m.getInviter().getCharacter(), m.getInvitee().getCharacter());
    }

    private DetailOrder find(String orderId) {
        return orders.findWithMatchById(orderId)
                .orElseThrow(() -> ApiException.notFound("ORDER_NOT_FOUND", "주문을 찾을 수 없어요."));
    }

    public record CheckoutResult(String mode, String orderId, Integer amount, String message) {
        static CheckoutResult fakeDoor() {
            return new CheckoutResult("FAKE_DOOR", null, null, "아직 준비 중이에요. 관심을 남겨 주셔서 고마워요!");
        }

        static CheckoutResult order(DetailOrder o) {
            return new CheckoutResult("MOCK", o.getId(), o.getAmount(), null);
        }
    }
}
