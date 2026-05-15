package com.project.inerrit.dto;

import com.project.inerrit.entity.Post;
import com.project.inerrit.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentDto {

    private Long id;

    private Long postId;

    private UserDto userDto;

    private String content;

    private Boolean anonymous = false;

    private Integer likeCount = 0;

    private LocalDateTime createdAt;

}
