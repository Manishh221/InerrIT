package com.project.inerrit.service.ServiceImpl;

import com.project.inerrit.dto.CommentDto;
import com.project.inerrit.dto.UserDto;
import com.project.inerrit.entity.Comment;
import com.project.inerrit.entity.Post;
import com.project.inerrit.entity.User;
import com.project.inerrit.globalExceptionHandler.ResourceNotFoundException;
import com.project.inerrit.globalExceptionHandler.UnauthorizedException;
import com.project.inerrit.repository.CommentRepository;
import com.project.inerrit.repository.PostRepository;
import com.project.inerrit.repository.UserRepository;
import com.project.inerrit.service.CommentService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class CommentServiceImpl implements CommentService {


    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    // ── ADD ──────────────────────────────────────────────────────────────────
    @Override
    @Transactional
    public CommentDto addComment(Long postId, String userEmail, CommentDto dto) {

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found: " + postId));

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userEmail));

        Comment comment = Comment.builder()
                .post(post)
                .user(user)
                .content(dto.getContent())
                .anonymous(dto.getAnonymous() != null ? dto.getAnonymous() : false)
                .likeCount(0)
                .build();

        Comment saved = commentRepository.save(comment);

        // keep commentCount in sync
        post.setCommentCount(post.getCommentCount() + 1);
        postRepository.save(post);

        return toDto(saved);
    }

    // ── GET BY POST ──────────────────────────────────────────────────────────
    @Override
    @Transactional(readOnly = true)
    public Page<CommentDto> getCommentsByPost(Long postId, Pageable pageable) {

        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found: " + postId);
        }

        return commentRepository
                .findByPostIdOrderByCreatedAtDesc(postId, pageable)
                .map(this::toDto);
    }

    // ── UPDATE ───────────────────────────────────────────────────────────────
    @Override
    @Transactional
    public CommentDto updateComment(Long commentId, String userEmail, CommentDto dto) {

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found: " + commentId));

        if (!comment.getUser().getEmail().equals(userEmail)) {
            throw new UnauthorizedException("You can only edit your own comments.");
        }

        comment.setContent(dto.getContent());
        if (dto.getAnonymous() != null) {
            comment.setAnonymous(dto.getAnonymous());
        }

        return toDto(commentRepository.save(comment));
    }

    // ── DELETE ───────────────────────────────────────────────────────────────
    @Override
    @Transactional
    public void deleteComment(Long commentId, String userEmail) {

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found: " + commentId));

        boolean isOwner = comment.getUser().getEmail().equals(userEmail);
        boolean isPostOwner = comment.getPost().getUser().getEmail().equals(userEmail);

        if (!isOwner && !isPostOwner) {
            throw new UnauthorizedException("Not authorised to delete this comment.");
        }

        Post post = comment.getPost();
        commentRepository.delete(comment);

        int updated = Math.max(0, post.getCommentCount() - 1);
        post.setCommentCount(updated);
        postRepository.save(post);
    }


    @Override
    @Transactional
    public CommentDto likeComment(Long commentId) {

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found: " + commentId));

        comment.setLikeCount(comment.getLikeCount() + 1);
        return toDto(commentRepository.save(comment));
    }

    // ── MAPPER ───────────────────────────────────────────────────────────────
    private CommentDto toDto(Comment c) {
        UserDto userDto = null;
        if (c.getUser() != null) {
            userDto = UserDto.builder()
                    .id(c.getUser().getId())
                    .username(c.getUser().getUsername())
                    .fullName(c.getUser().getFullName())
                    .email(c.getUser().getEmail())
                    .build();
        }

        return CommentDto.builder()
                .id(c.getId())
                .content(c.getContent())
                .anonymous(c.getAnonymous())
                .likeCount(c.getLikeCount())
                .createdAt(c.getCreatedAt())
                .userDto(userDto)
                .build();
    }
}
