package com.example.blog.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.blog.dto.PageResponseDTO;
import com.example.blog.dto.PostRequestDTO;
import com.example.blog.dto.PostResponseDTO;
import com.example.blog.dto.PostSummaryDTO;
import com.example.blog.entity.Post;
import com.example.blog.entity.Role;
import com.example.blog.entity.User;
import com.example.blog.exception.ResourceNotFoundException;
import com.example.blog.repository.PostRepository;
import com.example.blog.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class PostServiceTest {
    @Mock
    private PostRepository postRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PostService postService;

    private Post createPost(Long id, String title, String content) {
        User author = User.builder()
                .username("admin")
                .password("hashed")
                .role(Role.ADMIN)
                .build();
        Post post = new Post();
        post.setId(id);
        post.setTitle(title);
        post.setContent(content);
        post.setAuthor(author);
        return post;
    }

    @Test
    @DisplayName("getPostById: có bài thì trả về đúng dữ liệu")
    void getPostById_found() {
        // Arrange (chuẩn bị)
        Post post = createPost(1L, "Bai 1", "Noi dung 1");
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));

        // Act (gọi hàm cần test)
        PostResponseDTO result = postService.getPostById(1L);

        // Assert (kiểm tra kết quả)
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.title()).isEqualTo("Bai 1");
        assertThat(result.authorUsername()).isEqualTo("admin");
    }

    @Test
    @DisplayName("getPostById: không có bài thì ném ResourceNotFoundException")
    void getPostById_notFound() {
        when(postRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> postService.getPostById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("deletePost: không có bài thì không gọi delete")
    void deletePost_notFound() {
        when(postRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> postService.deletePost(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(postRepository, never()).delete(any());
    }

    @Test
    @DisplayName("createPost: không tìm thấy tác giả thì không lưu bài")
    void createPost_authorNotFound() {
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());
        PostRequestDTO dto = new PostRequestDTO("Tieu de", "Noi dung");

        assertThatThrownBy(() -> postService.createPost(dto, "ghost"))
                .isInstanceOf(IllegalStateException.class);
        verify(postRepository, never()).save(any());
    }

    @Test
    @DisplayName("getAllPost: nội dung dài bị cắt thành excerpt, nội dung ngắn giữ nguyên")
    void getAllPost_createsExcerpt() {
        String longContent = "a".repeat(300);
        Post longPost = createPost(1L, "Bai dai", longContent);
        Post shortPost = createPost(2L, "Bai ngan", "Ngan thoi");
        PageRequest pageable = PageRequest.of(0, 10);
        when(postRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(longPost, shortPost), pageable, 2));

        PageResponseDTO<PostSummaryDTO> result = postService.getAllPost(null, pageable);

        assertThat(result.totalElements()).isEqualTo(2);
        assertThat(result.content()).hasSize(2);
        String excerpt = result.content().get(0).excerpt();
        assertThat(excerpt).hasSize(153).endsWith("...");
        assertThat(result.content().get(1).excerpt()).isEqualTo("Ngan thoi");
    }
}
