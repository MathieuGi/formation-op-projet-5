package com.openclassrooms.mdd.mappers;

import com.openclassrooms.mdd.dto.TopicResponse;
import com.openclassrooms.mdd.models.Topic;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TopicMapper extends EntityMapper<TopicResponse, Topic> {
}
