package com.charmatch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.concurrent.*;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ApiFlowTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    private JsonNode postJson(String url, String body, int status) throws Exception {
        var req = post(url).contentType(MediaType.APPLICATION_JSON);
        if (body != null) req.content(body);
        String json = mvc.perform(req).andExpect(status().is(status)).andReturn().getResponse().getContentAsString();
        return om.readTree(json);
    }

    private JsonNode newMatch() throws Exception {
        JsonNode r = postJson("/api/results", "{\"answers\":\"LLLLFFFFSSSS\"}", 201);
        return postJson("/api/matches",
                "{\"inviterResultId\":\"" + r.get("resultId").asText() + "\",\"answers\":\"WWWWTTTTCCCC\"}", 201);
    }

    @Test
    void 결과_궁합_결제_상세까지_한_흐름() throws Exception {
        JsonNode r = postJson("/api/results", "{\"answers\":\"LLLLFFFFSSSS\"}", 201);
        assertThat(r.at("/character/code").asText()).isEqualTo("LFS");
        mvc.perform(get("/api/results/" + r.get("resultId").asText())).andExpect(status().isOk());

        JsonNode m = postJson("/api/matches",
                "{\"inviterResultId\":\"" + r.get("resultId").asText() + "\",\"answers\":\"WWWWTTTTCCCC\"}", 201);
        assertThat(m.at("/invitee/code").asText()).isEqualTo("WTC");
        String matchId = m.get("matchId").asText();

        JsonNode order = postJson("/api/matches/" + matchId + "/orders", null, 200);
        String orderId = order.get("orderId").asText();
        assertThat(order.get("amount").asInt()).isEqualTo(1900);

        mvc.perform(get("/api/orders/" + orderId + "/detail"))
                .andExpect(status().isPaymentRequired())
                .andExpect(jsonPath("$.code").value("PAYMENT_REQUIRED"));

        postJson("/api/orders/" + orderId + "/confirm", "{\"paymentKey\":\"mock_abc\",\"amount\":1900}", 200);
        // 같은 키로 다시 승인해도 200 (멱등)
        postJson("/api/orders/" + orderId + "/confirm", "{\"paymentKey\":\"mock_abc\",\"amount\":1900}", 200);

        mvc.perform(get("/api/orders/" + orderId + "/detail"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sections.length()").value(4));
    }

    @Test
    void 금액이_다르면_거절하고_PENDING_유지() throws Exception {
        String matchId = newMatch().get("matchId").asText();
        String orderId = postJson("/api/matches/" + matchId + "/orders", null, 200).get("orderId").asText();
        JsonNode err = postJson("/api/orders/" + orderId + "/confirm", "{\"paymentKey\":\"mock_x\",\"amount\":100}", 400);
        assertThat(err.get("code").asText()).isEqualTo("AMOUNT_MISMATCH");
        mvc.perform(get("/api/orders/" + orderId + "/detail")).andExpect(status().isPaymentRequired());
    }

    @Test
    void 없는_초대자_결과면_404이고_친구_결과도_남지_않는다() throws Exception {
        long before = statsCompleted();
        JsonNode err = postJson("/api/matches", "{\"inviterResultId\":\"nope\",\"answers\":\"WWWWTTTTCCCC\"}", 404);
        assertThat(err.get("code").asText()).isEqualTo("RESULT_NOT_FOUND");
        assertThat(statsCompleted()).isEqualTo(before);
    }

    @Test
    void 같은_주문을_동시에_승인해도_PAID_이벤트는_한_번() throws Exception {
        String matchId = newMatch().get("matchId").asText();
        String orderId = postJson("/api/matches/" + matchId + "/orders", null, 200).get("orderId").asText();
        long paidBefore = stats().get("paid").asLong();

        ExecutorService pool = Executors.newFixedThreadPool(4);
        CountDownLatch go = new CountDownLatch(1);
        List<Future<Integer>> fs = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            fs.add(pool.submit(() -> {
                go.await();
                return mvc.perform(post("/api/orders/" + orderId + "/confirm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"paymentKey\":\"mock_same\",\"amount\":1900}"))
                        .andReturn().getResponse().getStatus();
            }));
        }
        go.countDown();
        for (Future<Integer> f : fs) assertThat(f.get(10, TimeUnit.SECONDS)).isIn(200, 409);
        pool.shutdown();

        assertThat(stats().get("paid").asLong()).isEqualTo(paidBefore + 1);
    }

    @Test
    void 관리자_통계는_토큰이_필요하다() throws Exception {
        mvc.perform(get("/api/admin/stats")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/stats").header("X-Admin-Token", "wrong")).andExpect(status().isUnauthorized());
    }

    private JsonNode stats() throws Exception {
        String json = mvc.perform(get("/api/admin/stats").header("X-Admin-Token", "test-token"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return om.readTree(json);
    }

    private long statsCompleted() throws Exception { return stats().get("completed").asLong(); }
}
