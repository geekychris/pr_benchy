package com.prbotbenchmark.config;

import com.prbotbenchmark.repository.ExemplarRepoController;
import com.prbotbenchmark.repository.ExemplarRepoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * PRBENCHY-1: the backend holds a write-capable GitHub App key, so API calls
 * without credentials must be refused (401/403) instead of served.
 */
@WebMvcTest(controllers = ExemplarRepoController.class)
class ApiAuthenticationTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    ExemplarRepoService exemplarRepoService;

    @Test
    void unauthenticatedReadIsRefused() throws Exception {
        int status = mvc.perform(get("/api/repos")).andReturn().getResponse().getStatus();
        assertThat(status).as("GET /api/repos without credentials").isIn(401, 403);
    }

    @Test
    void unauthenticatedWriteIsRefused() throws Exception {
        int status = mvc.perform(post("/api/repos").contentType("application/json").content("{}"))
                .andReturn().getResponse().getStatus();
        assertThat(status).as("POST /api/repos without credentials").isIn(401, 403);
    }
}
