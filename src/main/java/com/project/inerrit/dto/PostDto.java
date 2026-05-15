package com.project.inerrit.dto;

import com.project.inerrit.enums.Category;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PostDto {

    private String userId;

    private Long id;

    private String title;

    private String content;

    private Category category;

    private String location;

    private Boolean anonymous = false;

    private Integer likeCount = 0;

    private Integer commentCount = 0;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private UserDto userDto;

    private List<CommentDto> commentsDto = new ArrayList<>();

}

