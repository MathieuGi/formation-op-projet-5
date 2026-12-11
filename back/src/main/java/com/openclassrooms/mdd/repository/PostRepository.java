package com.openclassrooms.mdd.repository;

import com.openclassrooms.mdd.models.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Integer> {
    List<Post> findAllByTopic_subscribers_IdOrderByCreatedAtDesc(int userId);
}
