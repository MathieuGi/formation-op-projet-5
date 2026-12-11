package com.openclassrooms.mdd.mappers;

import com.openclassrooms.mdd.dto.CommentResponse;
import com.openclassrooms.mdd.models.Comment;
import com.openclassrooms.mdd.models.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("CommentMapperTest")
@DisplayName("Comment mapper")
class CommentMapperTest {
    private final CommentMapper commentMapper = Mappers.getMapper(CommentMapper.class);

    @Nested
    @Tag("CommentFind")
    @DisplayName("Map comments for responses")
    class CommentResponseMapping {
        @Test
        @DisplayName("Mapping should copy content and author's username")
        void toDto_shouldMapCommentFields() {
            Comment comment = new Comment("comment");
            comment.setUser(new User("comment-author", "author@test.fr", "encoded-password"));

            CommentResponse result = commentMapper.toDto(comment);

            assertThat(result.getContent()).isEqualTo("comment");
            assertThat(result.getUsername()).isEqualTo("comment-author");
        }
    }
}
