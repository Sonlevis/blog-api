package com.example.blog.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({ "dev", "test" })
public class PostApiIntegrationTest {

        @Autowired
        private MockMvc mockMvc;

        private static final String VALID_POST = """
                        {"title": "Bai tu test", "content": "Noi dung tu test"}
                        """;

        private String loginAndGetToken(String username, String password) throws Exception {
                String json = """
                                {"username": "%s", "password": "%s"}
                                """.formatted(username, password);
                String response = mockMvc.perform(post("/api/v1/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                                .andExpect(status().isOk())
                                .andReturn().getResponse().getContentAsString();
                return JsonPath.read(response, "$.token");
        }

        @Test
        @DisplayName("Khách xem danh sách bài: 200, có thông tin phân trang")
        void getPosts_withoutToken() throws Exception {
                mockMvc.perform(get("/api/v1/posts"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.page").value(0))
                                .andExpect(jsonPath("$.size").value(10));
        }

        @Test
        @DisplayName("Tạo bài không có token: 401")
        void createPost_withoutToken() throws Exception {
                mockMvc.perform(post("/api/v1/posts")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(VALID_POST))
                                .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Tạo bài bằng tài khoản reader (USER): 403")
        void createPost_asReader() throws Exception {
                String token = loginAndGetToken("reader", "reader123");

                mockMvc.perform(post("/api/v1/posts")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(VALID_POST))
                                .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("Tạo bài bằng admin: 201, trả về bài vừa tạo")
        void createPost_asAdmin() throws Exception {
                String token = loginAndGetToken("admin", "admin123");

                mockMvc.perform(post("/api/v1/posts")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(VALID_POST))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").exists())
                                .andExpect(jsonPath("$.title").value("Bai tu test"))
                                .andExpect(jsonPath("$.authorUsername").value("admin"));
        }

        @Test
        @DisplayName("Tạo bài thiếu tiêu đề: 400, có lỗi ở field title")
        void createPost_blankTitle() throws Exception {
                String token = loginAndGetToken("admin", "admin123");

                mockMvc.perform(post("/api/v1/posts")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {"title": "", "content": "Noi dung"}
                                                """))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.errors.title").exists());
        }
}
