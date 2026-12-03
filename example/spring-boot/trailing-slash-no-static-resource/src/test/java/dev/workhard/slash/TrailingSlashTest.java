package dev.workhard.slash;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@SpringBootTest
class TrailingSlashTest {

    @Autowired
    WebApplicationContext context;

    MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void exactPathMatches() throws Exception {
        mvc.perform(get("/books/health")).andExpect(status().isOk()).andExpect(content().string("OK"));
        mvc.perform(get("/books/")).andExpect(status().isOk());
    }

    @Test
    void slashMismatchFallsToStaticResourceAndFails() throws Exception {
        // 컨트롤러 매칭 실패 -> 정적 리소스 탐색 -> 파일 없음 -> 404
        MvcResult result = mvc.perform(get("/books/health/")).andExpect(status().isNotFound()).andReturn();
        assertThat(result.getResolvedException()).isInstanceOf(NoResourceFoundException.class);

        // 반대 방향도 마찬가지: "/" 매핑은 /books 를 받지 않는다
        mvc.perform(get("/books")).andExpect(status().isNotFound());
    }
}
