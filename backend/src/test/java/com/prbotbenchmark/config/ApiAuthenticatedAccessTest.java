package com.prbotbenchmark.config;

import com.prbotbenchmark.repository.ExemplarRepoController;
import com.prbotbenchmark.repository.ExemplarRepoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** PRBENCHY-1: valid credentials are accepted, wrong ones refused. */
@WebMvcTest(controllers = ExemplarRepoController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = {"app.security.username=tester", "app.security.password=s3cret"})
class ApiAuthenticatedAccessTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    ExemplarRepoService exemplarRepoService;

    @Test
    void validCredentialsAreAccepted() throws Exception {
        mvc.perform(get("/api/repos").with(httpBasic("tester", "s3cret"))).andExpect(status().isOk());
    }

    @Test
    void wrongPasswordIsRefused() throws Exception {
        mvc.perform(get("/api/repos").with(httpBasic("tester", "nope"))).andExpect(status().isUnauthorized());
    }

    @Test
    void anonymousPostToWebhookIsNotBlockedBySecurityLayer() throws Exception {
        // no webhook controller in this slice -> 404, i.e. not 401/403
        mvc.perform(post("/api/webhooks/github").content("{}")).andExpect(status().isNotFound());
    }
}
