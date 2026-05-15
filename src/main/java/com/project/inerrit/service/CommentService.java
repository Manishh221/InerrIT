package com.project.inerrit.service;

import com.project.inerrit.dto.CommentDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CommentService {

    public CommentDto addComment(Long postId, String userEmail, CommentDto dto);
    public Page<CommentDto> getCommentsByPost(Long postId, Pageable pageable);
    public CommentDto updateComment(Long commentId, String userEmail, CommentDto dto);
    public void deleteComment(Long commentId, String userEmail);
    public CommentDto likeComment(Long commentId);
}
