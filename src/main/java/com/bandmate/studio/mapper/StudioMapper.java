package com.bandmate.studio.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.bandmate.studio.entity.Studio;
import com.bandmate.studio.entity.StudioFacility;
import com.bandmate.studio.entity.StudioRoom;

@Mapper
public interface StudioMapper {

	/** 스튜디오 등록 */
	int insertStudio(Studio studio);
	
	/** 방 등록 */
	int insertRoom(StudioRoom room);
	
	/** 스튜디오 시설 등록 */
	int insertFacility(StudioFacility facility);
	
	/** 임시저장 스튜디오 조회 */
	Studio getTempByMbrId(Long mbrId);
		
	/** 내 스튜디오 목록 조회 */
	List<Studio> getStudiosByMbrId(Long memberId);
	
	/** 스튜디오 정보 조회 */
	Studio getStudioInfoById(Long studioSn);
	
	/** 방 번호로 스튜디오 조회 */
	Studio getStudioInfoByRoomSn(Long roomSn);
	
	/** 스튜디오 방 정보 조회 */
	StudioRoom getStudioRoomInfoById(Long roomSn);
	
	/** 스튜디오 방 목록 조회(studioSn) */	
	List<StudioRoom> getStudioRoomsInfoById(Long studioSn);
	
	/** 스튜디오 시설 정보 조회(studioSn) */	
	List<StudioFacility> getStudioFacilitiesInfoById(Long studioSn);

	/** 스튜디오 업데이트 */
	int updateStudio(Studio studio);
		
	/** 방 업데이트 */
	int updateRoom(StudioRoom room);
	
	/** 스튜디오 방 전체 삭제 */
	int deleteRooms(Long studioSn);
	
	/** 스튜디오 시설 전체 삭제 */
	int deleteFacilities(Long studioSn);
	
	/** 스튜디오 삭제 */
	int deleteStudioById(Long studioSn);
	
	/** 선택된 방 삭제 */
	int deleteRoomById(Long roomSn);
	
	/** 선택된 시설 삭제 */
	int deleteFacilityById(@Param("studioSn")Long studioSn, @Param("studioFacilityCode")String studioFacilityCode);

	
}
