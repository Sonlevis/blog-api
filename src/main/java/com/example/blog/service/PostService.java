package com.example.blog.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.blog.dto.PageResponseDTO;
import com.example.blog.dto.PostRequestDTO;
import com.example.blog.dto.PostResponseDTO;
import com.example.blog.dto.PostSummaryDTO;
import com.example.blog.entity.Post;
import com.example.blog.entity.User;
import com.example.blog.exception.ResourceNotFoundException;
import com.example.blog.repository.PostRepository;
import com.example.blog.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class PostService {
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    private static final int EXCERPT_LENGTH = 150;

    public PageResponseDTO<PostSummaryDTO> getAllPost(String keyword, Pageable pageable) {
        Page<Post> posts;
        if (keyword == null || keyword.isBlank()) {
            posts = postRepository.findAll(pageable);
        } else {
            posts = postRepository.findByTitleContainingIgnoreCase(keyword.trim(), pageable);
        }
        return PageResponseDTO.from(posts.map(this::toSummaryDTO));
    }

    public PostResponseDTO getPostById(Long id) {
        Post post = findPostOrThrow(id);
        return toResponseDTO(post);
    }

    public PostResponseDTO createPost(PostRequestDTO dto, String username) {
        User author = userRepository.findByUsername(username).orElseThrow(
                () -> new IllegalStateException("Không tìm thấy tác giả" + username));
        Post post = new Post();
        post.setTitle(dto.title());
        post.setContent(dto.content());
        post.setAuthor(author);

        Post saved = postRepository.save(post);
        return toResponseDTO(saved);
    }

    public PostResponseDTO updatePost(Long id, PostRequestDTO dto) {
        Post post = findPostOrThrow(id);
        post.setTitle(dto.title());
        post.setContent(dto.content());

        Post saved = postRepository.saveAndFlush(post);
        return toResponseDTO(saved);
    }

    public void deletePost(Long id) {
        Post post = findPostOrThrow(id);
        postRepository.delete(post);
    }

    private Post findPostOrThrow(Long id) {
        return postRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Không tìm thấy bài viết có id = " + id));
    }

    private PostResponseDTO toResponseDTO(Post post) {
        return new PostResponseDTO(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getAuthor().getUsername(),
                post.getCreatedAt(),
                post.getUpdatedAt());
    }

    private PostSummaryDTO toSummaryDTO(Post post) {
        return new PostSummaryDTO(
                post.getId(),
                post.getTitle(),
                createExcerpt(post.getContent()),
                post.getAuthor().getUsername(),
                post.getCreatedAt());
    }

    private String createExcerpt(String content) {
        if (content.length() <= EXCERPT_LENGTH) {
            return content;
        }
        return content.substring(0, EXCERPT_LENGTH).trim() + "...";
    }
}
