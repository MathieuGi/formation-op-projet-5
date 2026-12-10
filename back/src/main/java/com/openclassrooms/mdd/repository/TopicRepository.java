package com.openclassrooms.mdd.repository;

import com.openclassrooms.mdd.models.Topic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TopicRepository extends JpaRepository<Topic, Integer> {
    boolean existsById(int id);

    @Query("SELECT t.id FROM Topic t join t.subscribers u where u.id = :userId")
    List<Integer> findSubscribedTopicIdsByUserId(@Param("userId") int userId);

    List<Topic> findAllBySubscribers_Id(int userId);
}
