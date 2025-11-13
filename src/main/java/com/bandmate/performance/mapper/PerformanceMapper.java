package com.bandmate.performance.mapper;

import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import com.bandmate.performance.dto.EventBBSWriteRequestDTO;

@Mapper
public interface PerformanceMapper {

    void insertComtnBbs(EventBBSWriteRequestDTO dto);

    void insertEventBbs(Map<String, Object> map);

    void insertEventGenre(Map<String, Object> map);
}
