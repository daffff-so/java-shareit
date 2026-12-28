package ru.practicum.shareit;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ShareItIntegrationTest {
    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper json;

    @Test
    void userAndItemLifecycle() throws Exception {
        String user = mvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Darya\",\"email\":\"darya@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn()
                .getResponse()
                .getContentAsString();

        long id = json.readTree(user).get("id").asLong();

        mvc.perform(post("/items")
                        .header("X-Sharer-User-Id", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Дрель\",\"description\":\"Ударная дрель\","
                                + "\"available\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Дрель"));

        mvc.perform(get("/items/search").param("text", "дрель"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].description").value("Ударная дрель"));
    }

    @Test
    void rejectsNonPositiveIdentifiers() throws Exception {
        mvc.perform(get("/users/0"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/items/-1"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/items").header("X-Sharer-User-Id", 0))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/items").header("X-Sharer-User-Id", "invalid"))
                .andExpect(status().isBadRequest());
    }
}

