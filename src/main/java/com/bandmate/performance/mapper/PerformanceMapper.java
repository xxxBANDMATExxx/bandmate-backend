package com.bandmate.performance.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import com.bandmate.performance.dto.EventBBSWriteRequestDTO;

@Mapper
public interface PerformanceMapper {

	 void insertComtnBbs(EventBBSWriteRequestDTO dto);
	    void insertEventBbs(Map<String, Object> eventMap);
	    void insertEventGenre(Map<String, Object> paramMap);
	    void insertAttachedFile(Long eventPostNo, Long fileId);

	    EventBBSWriteRequestDTO selectEventBbs(Long eventPostNo);
	    String selectEventGenre(Long eventPostNo);

	    List<Long> selectAttachedFiles(Long eventPostNo);
	    List<EventBBSWriteRequestDTO> selectEventList(Map<String, Object> paramMap);

	    void updateEventBbs(Map<String, Object> eventMap);
	    void updateEventGenre(Map<String, Object> paramMap);

	    void deleteAttachedFiles(Long eventPostNo);
	    	
	    void deleteEventGenre(Long eventPostNo);

	    void deleteEventBbs(Long eventPostNo);

	    void deleteComtnBbs(Long postNo);



}
