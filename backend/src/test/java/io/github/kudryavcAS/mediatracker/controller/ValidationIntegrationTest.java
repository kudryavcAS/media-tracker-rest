package io.github.kudryavcAS.mediatracker.controller;

import io.github.kudryavcAS.mediatracker.AbstractIntegrationTest;
import io.github.kudryavcAS.mediatracker.dto.MediaItemRequest;
import io.github.kudryavcAS.mediatracker.model.ContentType;
import io.github.kudryavcAS.mediatracker.model.MediaFormat;
import io.github.kudryavcAS.mediatracker.model.WatchStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
@AutoConfigureMockMvc
class ValidationIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Test
    void pageSizeAboveMaxIsRejectedWith400() throws Exception {
        mockMvc.perform(get("/api/v1/media").param("size", "500"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void pageSizeZeroIsRejectedWith400() throws Exception {
        mockMvc.perform(get("/api/v1/media").param("size", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void pageSizeWithinLimitIsAccepted() throws Exception {
        mockMvc.perform(get("/api/v1/media").param("size", "200"))
                .andExpect(status().isOk());
    }

    @Test
    void markingCompletedWithFutureWatchedAtIsRejectedWith400() throws Exception {
        MediaItemRequest createRequest = new MediaItemRequest(
                ContentType.MOVIE, "Interstellar", MediaFormat.LIVE_ACTION,
                2014, 169, "Christopher Nolan", WatchStatus.PLANNED, null, null
        );

        String createResponseJson = mockMvc.perform(post("/api/v1/media")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String createdId = jsonMapper.readTree(createResponseJson).get("id").asString();

        String futureDate = LocalDateTime.now().plusDays(1).toString();

        mockMvc.perform(post("/api/v1/media/{id}/complete", createdId)
                        .param("watchedAt", futureDate))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}