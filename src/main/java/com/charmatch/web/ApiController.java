package com.charmatch.web;

import com.charmatch.match.MatchService;
import com.charmatch.order.DetailOrder;
import com.charmatch.order.OrderService;
import com.charmatch.quiz.QuizService;
import com.charmatch.web.Dtos.*;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final QuizService quiz;
    private final MatchService matches;
    private final OrderService orders;

    public ApiController(QuizService quiz, MatchService matches, OrderService orders) {
        this.quiz = quiz;
        this.matches = matches;
        this.orders = orders;
    }

    @PostMapping("/results")
    @ResponseStatus(HttpStatus.CREATED)
    public ResultView submit(@Valid @RequestBody SubmitRequest req) {
        return ResultView.of(quiz.submit(req.answers()));
    }

    @GetMapping("/results/{id}")
    public ResultView result(@PathVariable String id) {
        return ResultView.of(quiz.get(id));
    }

    @PostMapping("/matches")
    @ResponseStatus(HttpStatus.CREATED)
    public MatchView createMatch(@Valid @RequestBody MatchRequest req) {
        return MatchView.of(matches.create(req.inviterResultId(), req.answers()));
    }

    @GetMapping("/matches/{id}")
    public MatchView match(@PathVariable String id) {
        return MatchView.of(matches.get(id));
    }

    @PostMapping("/matches/{id}/orders")
    public OrderService.CheckoutResult checkout(@PathVariable String id) {
        return orders.checkout(id);
    }

    @PostMapping("/orders/{id}/confirm")
    public OrderView confirm(@PathVariable String id, @Valid @RequestBody ConfirmRequest req) {
        DetailOrder o = orders.confirm(id, req.paymentKey(), req.amount());
        return new OrderView(o.getId(), o.getStatus().name(), o.getAmount());
    }

    @GetMapping("/orders/{id}/detail")
    public Map<String, Object> detail(@PathVariable String id) {
        List<?> sections = orders.detail(id);
        return Map.of("orderId", id, "sections", sections);
    }
}
