package dev.mediaportal;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.stream.Stream;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class ContentApiTest {
    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17-alpine");

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    static Stream<Arguments> contentTypes() {
        return Stream.of(
                Arguments.of("/api/articles", """
                        {"title":"Before","text":"City news","author":"Anna","publishedOn":"2026-12-01"}
                        """),
                Arguments.of("/api/videos", """
                        {"title":"Before","url":"https://example.com/video.mp4","durationSeconds":120}
                        """),
                Arguments.of("/api/podcasts", """
                        {"title":"Before","episodes":[]}
                        """)
        );
    }

    @ParameterizedTest
    @MethodSource("contentTypes")
    void createsReadsUpdatesAndDeletesContent(String path, String body) throws Exception {
        long id = create(path, body);
        String item = path + "/" + id;
        ObjectNode expected = (ObjectNode) json.readTree(body);
        expected.put("id", id);

        mvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")].title").value("Before"));
        mvc.perform(get(item))
                .andExpect(status().isOk())
                .andExpect(content().json(expected.toString()));

        String updated = body.replace("Before", "After");
        mvc.perform(put(item).contentType(MediaType.APPLICATION_JSON).content(updated))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("After"));
        mvc.perform(get(item)).andExpect(jsonPath("$.title").value("After"));

        mvc.perform(delete(item)).andExpect(status().isNoContent());
        mvc.perform(get(item))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void savesChangesAndRemovesNestedEpisodes() throws Exception {
        String body = """
                {"title":"Radio","episodes":[
                  {"number":2,"title":"Second","audioUrl":"https://example.com/2.mp3","durationSeconds":90},
                  {"number":1,"title":"First","audioUrl":"https://example.com/1.mp3","durationSeconds":60}
                ]}
                """;
        String item = "/api/podcasts/" + create("/api/podcasts", body);
        mvc.perform(get(item))
                .andExpect(jsonPath("$.episodes[0].number").value(1))
                .andExpect(jsonPath("$.episodes[1].number").value(2));

        mvc.perform(put(item).contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"Radio","episodes":[
                  {"number":2,"title":"Edited","audioUrl":"https://example.com/new.mp3","durationSeconds":99},
                  {"number":3,"title":"Third","audioUrl":"https://example.com/3.mp3","durationSeconds":45}
                ]}
                """)).andExpect(status().isOk());
        mvc.perform(get(item))
                .andExpect(jsonPath("$.episodes.length()").value(2))
                .andExpect(jsonPath("$.episodes[0].number").value(2))
                .andExpect(jsonPath("$.episodes[0].title").value("Edited"))
                .andExpect(jsonPath("$.episodes[0].durationSeconds").value(99))
                .andExpect(jsonPath("$.episodes[1].number").value(3));
        mvc.perform(delete(item)).andExpect(status().isNoContent());
        mvc.perform(get(item)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidFieldsAndUnreadableJson() throws Exception {
        mvc.perform(post("/api/videos").contentType(MediaType.APPLICATION_JSON).content("""
                {"title":" ","url":"not-a-url","durationSeconds":0}
                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.url").exists())
                .andExpect(jsonPath("$.errors.durationSeconds").exists());

        mvc.perform(post("/api/podcasts").contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"Radio","episodes":[{"number":0,"title":"First","audioUrl":"wrong","durationSeconds":30}]}
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors['episodes[0].number']").exists())
                .andExpect(jsonPath("$.errors['episodes[0].audioUrl']").exists());

        mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").exists());

        mvc.perform(post("/api/videos").contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"Clip","url":"https://example.com/clip.mp4","durationSeconds":1.5}
                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void rejectsDuplicateEpisodeNumbers() throws Exception {
        mvc.perform(post("/api/podcasts").contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"Radio","episodes":[
                  {"number":1,"title":"First","audioUrl":"https://example.com/1.mp3","durationSeconds":60},
                  {"number":1,"title":"Duplicate","audioUrl":"https://example.com/2.mp3","durationSeconds":90}
                ]}
                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Повторяется номер эпизода 1"));
    }

    private long create(String path, String body) throws Exception {
        byte[] response = mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsByteArray();
        return json.readTree(response).get("id").asLong();
    }
}
