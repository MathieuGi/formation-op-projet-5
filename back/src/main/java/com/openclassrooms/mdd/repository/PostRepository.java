package com.openclassrooms.mdd.repository;

import com.openclassrooms.mdd.models.Post;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PostRepository extends JpaRepository<Post, Integer> {
    @EntityGraph(attributePaths = {"topic", "author"})
    List<Post> findAll();

    @EntityGraph(attributePaths = {"topic", "author"})
    List<Post> findAllByTopic_subscribers_IdOrderByCreatedAtDesc(int userId);

    @EntityGraph(attributePaths = {"topic", "author"})
    Optional<Post> findById(int id);
}
