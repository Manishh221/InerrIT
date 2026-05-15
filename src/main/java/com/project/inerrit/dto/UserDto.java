package com.project.inerrit.dto;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDto  {

    private Long id;

    private String email;

    private String fullName;

    private String username;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    private String location;

    private String bio;

    private Boolean active = true;

    private Boolean verified;

    private List<PostDto> postsDto;

    private List<CommentDto> commentsDto;
  }
