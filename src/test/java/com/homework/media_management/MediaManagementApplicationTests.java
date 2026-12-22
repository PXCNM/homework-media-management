package com.homework.media_management;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.net.URI;
import java.time.Clock;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class MediaManagementApplicationTests {

    private static final Instant CURRENT_HOUR = Instant.parse("2026-12-19T13:00:00Z");
    private static final String ARTICLE = """
            {"title":"News","contents":"Article text","authorId":1,"publishDate":"2026-12-19"}
            """;
    private static final String VIDEO = """
            {"title":"Film","url":"https://example.com/film.mp4","durationSeconds":120}
            """;
    private static final String PODCAST = """
            {"title":"Show","episodes":[
              {"number":2,"title":"Second","audioUrl":"https://example.com/2.mp3","durationSeconds":120},
              {"number":1,"title":"First","audioUrl":"https://example.com/1.mp3","durationSeconds":60}
            ]}
            """;

    @Autowired MockMvc mvc;
    @Autowired StringRedisTemplate redis;
    @Autowired JdbcTemplate jdbc;
    @MockitoBean Clock clock;

    @BeforeEach
    void resetFixtures() {
        when(clock.instant()).thenReturn(CURRENT_HOUR.plusSeconds(1800));
        jdbc.execute("truncate article, video, podcast, podcast_episode restart identity");
        redis.execute(connection -> {
            connection.serverCommands().flushDb();
            return null;
        }, false);
    }

    @Test
    void createsListsReadsUpdatesAndDeletesArticles() throws Exception {
        mvc.perform(get("/api/authors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Demo Author"));
        String path = create("/api/articles", ARTICLE);
        mvc.perform(get("/api/articles")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("News"));

        mvc.perform(get(path)).andExpect(status().isOk())
                .andExpect(jsonPath("$.publishDate").value("2026-12-19"))
                .andExpect(jsonPath("$.author.name").value("Demo Author"));
        String key = cacheKey(path);
        assertThat(redis.hasKey(key)).isTrue();

        mvc.perform(put(path).contentType(MediaType.APPLICATION_JSON)
                        .content(ARTICLE.replace("News", "Revised news")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Revised news"));
        assertThat(redis.hasKey(key)).isFalse();

        mvc.perform(get(path)).andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Revised news"));
        assertThat(redis.hasKey(key)).isTrue();
        mvc.perform(delete(path)).andExpect(status().isNoContent());
        assertThat(redis.hasKey(key)).isFalse();
        mvc.perform(get(path)).andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        mvc.perform(delete(path)).andExpect(status().isNotFound());
    }

    @Test
    void createsListsReadsUpdatesAndDeletesVideos() throws Exception {
        String path = create("/api/videos", VIDEO);
        mvc.perform(get("/api/videos")).andExpect(status().isOk()).andExpect(jsonPath("$[0].title").value("Film"));
        mvc.perform(get(path)).andExpect(status().isOk()).andExpect(jsonPath("$.durationSeconds").value(120));
        mvc.perform(put(path).contentType(MediaType.APPLICATION_JSON).content(VIDEO.replace("120", "180")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.durationSeconds").value(180));
        assertThat(redis.hasKey(cacheKey(path))).isFalse();
        mvc.perform(get(path)).andExpect(status().isOk()).andExpect(jsonPath("$.durationSeconds").value(180));
        mvc.perform(delete(path)).andExpect(status().isNoContent());
        assertThat(redis.hasKey(cacheKey(path))).isFalse();
        mvc.perform(put(path).contentType(MediaType.APPLICATION_JSON).content(VIDEO)).andExpect(status().isNotFound());
    }

    @Test
    void createsListsReadsUpdatesAndDeletesPodcastsAndTheirEpisodes() throws Exception {
        String path = create("/api/podcasts", PODCAST);
        mvc.perform(get("/api/podcasts")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].episodes.length()").value(2))
                .andExpect(jsonPath("$[0].episodes[0].number").value(1))
                .andExpect(jsonPath("$[0].episodes[1].number").value(2));
        mvc.perform(get(path)).andExpect(status().isOk());
        mvc.perform(put(path).contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"New show","episodes":[
                  {"number":3,"title":"Third","audioUrl":"https://example.com/3.mp3","durationSeconds":90},
                  {"number":2,"title":"Revised","audioUrl":"https://example.com/2.mp3","durationSeconds":150}
                ]}
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.episodes.length()").value(2))
                .andExpect(jsonPath("$.episodes[0].number").value(2))
                .andExpect(jsonPath("$.episodes[1].number").value(3));
        assertThat(redis.hasKey(cacheKey(path))).isFalse();
        mvc.perform(get(path)).andExpect(status().isOk())
                .andExpect(jsonPath("$.episodes[0].title").value("Revised"))
                .andExpect(jsonPath("$.episodes[0].durationSeconds").value(150));
        mvc.perform(delete(path)).andExpect(status().isNoContent());
        assertThat(redis.hasKey(cacheKey(path))).isFalse();
        assertThat(jdbc.queryForObject("select count(*) from podcast_episode", Long.class)).isZero();
        mvc.perform(get(path)).andExpect(status().isNotFound());
    }

    @Test
    void reportsInvalidInputWithProblemDetails() throws Exception {
        mvc.perform(post("/api/videos").contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"","url":"https:///no-host","durationSeconds":0}
                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors.length()").value(3));
        mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        mvc.perform(post("/api/videos").contentType(MediaType.APPLICATION_JSON)
                        .content(VIDEO.replace("120", "1.5")))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON)
                        .content(ARTICLE.replace("authorId\":1", "authorId\":999")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Author 999 was not found"));
        mvc.perform(post("/api/podcasts").contentType(MediaType.APPLICATION_JSON)
                        .content(PODCAST.replace("\"number\":2", "\"number\":1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Duplicate episode number 1"));
        mvc.perform(post("/api/podcasts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Show\",\"episodes\":[null]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("episodes[0]"));
        mvc.perform(get("/api/videos/0")).andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void ranksAllContentTypesAndCountsCacheHitsButIgnoresListsAndMissingContent() throws Exception {
        String article = create("/api/articles", ARTICLE);
        String video = create("/api/videos", VIDEO);
        String podcast = create("/api/podcasts", PODCAST);
        assertThat(article).endsWith("/1");
        assertThat(video).endsWith("/1");
        assertThat(podcast).endsWith("/1");

        view(article, 2);
        view(video, 3);
        view(podcast, 1);
        mvc.perform(get("/api/videos")).andExpect(status().isOk());
        mvc.perform(get("/api/videos/999")).andExpect(status().isNotFound());

        mvc.perform(get("/api/content/popular")).andExpect(status().isOk())
                .andExpect(jsonPath("$.hourStart").value(CURRENT_HOUR.toString()))
                .andExpect(jsonPath("$.items.length()").value(3))
                .andExpect(jsonPath("$.items[0].type").value("VIDEO"))
                .andExpect(jsonPath("$.items[0].views").value(3))
                .andExpect(jsonPath("$.items[1].type").value("ARTICLE"))
                .andExpect(jsonPath("$.items[1].views").value(2))
                .andExpect(jsonPath("$.items[2].type").value("PODCAST"))
                .andExpect(jsonPath("$.items[2].views").value(1));

        mvc.perform(delete(video)).andExpect(status().isNoContent());
        mvc.perform(get("/api/content/popular"))
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.items[0].type").value("ARTICLE"))
                .andExpect(jsonPath("$.items[1].type").value("PODCAST"));

        when(clock.instant()).thenReturn(CURRENT_HOUR.plusSeconds(3600));
        mvc.perform(get("/api/content/popular")).andExpect(jsonPath("$.items").isEmpty());
        view(article, 1);
        mvc.perform(get("/api/content/popular")).andExpect(jsonPath("$.items[0].views").value(1));
    }

    @Test
    void capsTheLeaderboardAtTenItems() throws Exception {
        for (int item = 0; item < 11; item++) {
            view(create("/api/videos", VIDEO), 1);
        }
        mvc.perform(get("/api/content/popular")).andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(10));
    }

    @Test
    void servesTheSwaggerUiAndOpenApiDocument() throws Exception {
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/articles'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/content/popular'].get").exists());
    }

    private String create(String endpoint, String body) throws Exception {
        String location = mvc.perform(post(endpoint).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn().getResponse().getHeader("Location");
        return URI.create(location).getPath();
    }

    private void view(String endpoint, int views) throws Exception {
        for (int view = 0; view < views; view++) {
            mvc.perform(get(endpoint)).andExpect(status().isOk());
        }
    }

    private String cacheKey(String path) {
        String[] parts = path.split("/");
        return "media:cache:" + parts[2] + "::" + parts[3];
    }

}
