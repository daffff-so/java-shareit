package ru.practicum.shareit;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.booking.BookingRepository;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@AutoConfigureMockMvc
class BookingIntegrationTest {
    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper json;
    @Autowired
    private BookingRepository bookings;
    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    void bookingRequiresOwnerApprovalAndRestrictsAccess() throws Exception {
        long owner = createUser("owner2@example.com");
        long booker = createUser("booker2@example.com");
        long stranger = createUser("stranger2@example.com");
        String itemBody = mvc.perform(post("/items").header("X-Sharer-User-Id", owner)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Drill\",\"description\":\"Tool\",\"available\":true}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        long item = json.readTree(itemBody).get("id").asLong();
        String request = json.writeValueAsString(java.util.Map.of("itemId", item,
                "start", LocalDateTime.now().plusDays(1).toString(), "end", LocalDateTime.now().plusDays(2).toString()));
        String bookingBody = mvc.perform(post("/bookings").header("X-Sharer-User-Id", booker)
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("WAITING"))
                .andReturn().getResponse().getContentAsString();
        long booking = json.readTree(bookingBody).get("id").asLong();
        mvc.perform(get("/bookings/{id}", booking).header("X-Sharer-User-Id", stranger))
                .andExpect(status().isNotFound());
        mvc.perform(patch("/bookings/{id}", booking).param("approved", "true")
                        .header("X-Sharer-User-Id", owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("APPROVED"));
        mvc.perform(get("/bookings").param("state", "FUTURE").header("X-Sharer-User-Id", booker))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(booking));
        mvc.perform(post("/items/{id}/comment", item).header("X-Sharer-User-Id", booker)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"text\":\"Good\"}"))
                .andExpect(status().isBadRequest());
        Booking past = bookings.findById(booking).orElseThrow();
        past.setStart(LocalDateTime.now().minusDays(2));
        past.setEnd(LocalDateTime.now().minusDays(1));
        bookings.save(past);
        mvc.perform(post("/items/{id}/comment", item).header("X-Sharer-User-Id", booker)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"text\":\"Good\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.authorName").value("User"));
        mvc.perform(get("/items/{id}", item).header("X-Sharer-User-Id", owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.comments[0].text").value("Good"))
                .andExpect(jsonPath("$.lastBooking.id").value(booking));

        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();
        mvc.perform(get("/items").header("X-Sharer-User-Id", owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].lastBooking.id").value(booking))
                .andExpect(jsonPath("$[0].comments[0].text").value("Good"));
        long singleItemQueries = statistics.getPrepareStatementCount();

        mvc.perform(post("/items").header("X-Sharer-User-Id", owner)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Saw\",\"description\":\"Tool\",\"available\":true}"))
                .andExpect(status().isOk());
        statistics.clear();
        mvc.perform(get("/items").header("X-Sharer-User-Id", owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].lastBooking.id").value(booking))
                .andExpect(jsonPath("$[0].comments[0].text").value("Good"))
                .andExpect(jsonPath("$[1].comments.length()").value(0));
        assertEquals(singleItemQueries, statistics.getPrepareStatementCount());
        statistics.setStatisticsEnabled(false);
    }

    private long createUser(String email) throws Exception {
        String body = mvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(java.util.Map.of("name", "User", "email", email))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode node = json.readTree(body);
        return node.get("id").asLong();
    }
}
