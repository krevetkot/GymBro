package ru.itmo.gymbro.matching.adapter.in.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;
import ru.itmo.gymbro.AbstractIntegrationTest;
import ru.itmo.gymbro.TestTokens;
import ru.itmo.gymbro.matching.adapter.out.persistence.MatchEntity;
import ru.itmo.gymbro.matching.adapter.out.persistence.MatchRepository;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MatchesApiIntegrationTest extends AbstractIntegrationTest {

    private static final String MATCHES = "/api/v1/matches";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private MatchRepository matches;

    private MockMvc mvc;
    private long viewer;
    private long older;
    private long newer;
    private long stranger;

    @BeforeEach
    void setUp() {
        mvc = securedMvc(context);
        viewer = newUser();
        older = newUser();
        newer = newUser();
        stranger = newUser();
        Instant now = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        matches.save(pair(viewer, older, now.minus(2, ChronoUnit.DAYS)));
        matches.save(pair(newer, viewer, now.minus(1, ChronoUnit.HOURS)));
        matches.save(pair(older, stranger, now));
    }

    @Test
    @DisplayName("Список мэтчей: только свои, партнёр с любой стороны пары, сначала новые")
    void listsOwnMatchesNewestFirst() throws Exception {
        mvc.perform(get(MATCHES).header(HttpHeaders.AUTHORIZATION, TestTokens.bearer(viewer)))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Total-Count", "2"))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].partnerUserId", contains((int) newer, (int) older)))
                .andExpect(jsonPath("$[0].matchId").isNumber())
                .andExpect(jsonPath("$[0].matchedAt").isNotEmpty());
    }

    @Test
    @DisplayName("Страницы: размер из запроса, общее количество в заголовке")
    void pagesMatches() throws Exception {
        mvc.perform(get(MATCHES).header(HttpHeaders.AUTHORIZATION, TestTokens.bearer(viewer)).param("size", "1").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Total-Count", "2"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].partnerUserId").value(older));
    }

    @Test
    @DisplayName("Сортировка из запроса игнорируется, больше 50 записей не отдаётся")
    void ignoresClientSortAndCapsSize() throws Exception {
        mvc.perform(get(MATCHES).header(HttpHeaders.AUTHORIZATION, TestTokens.bearer(viewer)).param("sort", "user1Id,asc").param("size", "1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].partnerUserId", contains((int) newer, (int) older)));
    }

    @Test
    @DisplayName("Нет мэтчей — пустой список и нулевое количество")
    void returnsEmptyListWithoutMatches() throws Exception {
        long lonely = newUser();

        mvc.perform(get(MATCHES).header(HttpHeaders.AUTHORIZATION, TestTokens.bearer(lonely)))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Total-Count", "0"))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("Без токена — 401, забаненный пользователь — 403")
    void checksCurrentUser() throws Exception {
        mvc.perform(get(MATCHES)).andExpect(status().isUnauthorized());

        testUsers.ban(viewer);

        mvc.perform(get(MATCHES).header(HttpHeaders.AUTHORIZATION, TestTokens.bearer(viewer))).andExpect(status().isForbidden());
    }

    private long newUser() {
        return testUsers.active();
    }

    private static MatchEntity pair(long one, long another, Instant createdAt) {
        return new MatchEntity(null, Math.min(one, another), Math.max(one, another), createdAt);
    }
}
