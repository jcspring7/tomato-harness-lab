package tomato;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tomato.server.TomatoApplication;
import tomato.tasks.Due;
import tomato.tasks.TaskService;

@SpringBootTest(classes = TomatoApplication.class)
@AutoConfigureMockMvc
@DisplayName("할 일 API")
class ApiTest {

    @Autowired
    MockMvc mvc;

    @BeforeEach
    void setUp() {
        TaskService.resetTasks();
    }

    @Test
    @DisplayName("POST /api/tasks 로 저장하고 GET 으로 본다")
    void createAndList() throws Exception {
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"보고서 쓰기\", \"due\": \"2026-12-10\"}"))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/tasks"))
                .andExpect(jsonPath("$[*].title", hasItem("보고서 쓰기")));
    }

    // ── 재현 테스트: 마감일이 오늘인 할 일은 「기한 지남」이 아니다 ──

    @Test
    @DisplayName("GET /api/tasks — 마감일이 오늘인 할 일은 overdue 가 false 다")
    void dueTodayIsNotOverdueInList() throws Exception {
        // GET /api/tasks 는 현재 시각을 쓰므로 고정할 수 없다 — 마감일을 오늘 날짜로 만든다(자정 직전 실행은 흔들릴 수 있다)
        String today = Due.toDateString(LocalDateTime.now());
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"오늘 마감\", \"due\": \"" + today + "\"}"))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/tasks"))
                .andExpect(jsonPath("$[?(@.title=='오늘 마감')].overdue", hasItem(false)));
    }

    @Test
    @DisplayName("GET /api/notify/preview — 마감일이 오늘이면 기한 지남 메일 목록에 없다")
    void previewHasNoOverdueMailOnDueDay() throws Exception {
        TaskService.createTask("오늘 마감", "2026-12-07");
        mvc.perform(get("/api/notify/preview").param("date", "2026-12-07"))
                .andExpect(jsonPath("$.reminders", hasSize(1)))
                .andExpect(jsonPath("$.overdue", hasSize(0)));
    }

    @Test
    @DisplayName("없는 상태 값이면 400")
    void unknownStatus() throws Exception {
        String created = mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"보고서 쓰기\", \"due\": \"2026-12-10\"}"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        int id = JsonPath.read(created, "$.id");
        mvc.perform(patch("/api/tasks/" + id + "/status").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"paused\"}"))
                .andExpect(status().isBadRequest());
    }
}
