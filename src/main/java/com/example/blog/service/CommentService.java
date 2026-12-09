package com.example.blog.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.blog.dto.CommentRequestDTO;
import com.example.blog.dto.CommentResponseDTO;
import com.example.blog.entity.Comment;
import com.example.blog.entity.Post;
import com.example.blog.exception.ResourceNotFoundException;
import com.example.blog.repository.CommentRepository;
import com.example.blog.repository.PostRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class CommentService {
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;

    public List<CommentResponseDTO> getCommentsByPost(Long postId) {
        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Không tìm thấy bài viết có id: " + postId);
        }

        return commentRepository.findByPostIdOrderByCreatedAtDesc(postId)
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public CommentResponseDTO createComment(Long postId, CommentRequestDTO dto) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài viết có id: " + postId));

        Comment comment = new Comment();
        comment.setAuthorName(dto.authorName());
        comment.setContent(dto.content());
        comment.setEditToken(UUID.randomUUID().toString());
        comment.setPost(post);

        Comment saved = commentRepository.save(comment);
        return toResponseDTO(saved);
    }

    public void deleteComment(Long id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bình luận có id: " + id));

        commentRepository.delete(comment);
    }

    private CommentResponseDTO toResponseDTO(Comment comment) {
        return new CommentResponseDTO(
                comment.getId(),
                comment.getPost().getId(),
                comment.getAuthorName(),
                comment.getContent(),
                comment.getCreatedAt());
    }

}
