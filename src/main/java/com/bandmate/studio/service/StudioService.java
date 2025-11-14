package com.bandmate.studio.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;
import com.bandmate.file.service.FileService;
import com.bandmate.studio.dto.RoomRequestDTO;
import com.bandmate.studio.dto.RoomResponseDTO;
import com.bandmate.studio.dto.StudioRequestDTO;
import com.bandmate.studio.dto.StudioResponseDTO;
import com.bandmate.studio.entity.Studio;
import com.bandmate.studio.entity.StudioFacility;
import com.bandmate.studio.entity.StudioRoom;
import com.bandmate.studio.mapper.StudioMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Transactional
@Slf4j
@RequiredArgsConstructor
@Service
public class StudioService {

	private final StudioMapper studioMapper;
	private final FileService fileService;

    /**
     * 스튜디오 생성 (임시저장 or 완료)
     * 
     * 로직:
     * 1. StudioRequestDTO → Studio Entity 변환
     * 2. MyBatis가 생성된 studioId를 Entity에 자동 세팅
     * 3. 각 Room 저장 (studioId로 FK 연결)
     * 4. 각 Facility 저장 (studioId로 FK 연결)
     * 5. StudioResponseDTO로 변환하여 반환
     */
    public StudioResponseDTO createStudio(StudioRequestDTO requestDTO, boolean isTemp) {
    	
        Studio studio = new Studio();
        studio.setMbrId(1L);  // ← 임시로 고정값 (나중에 JWT에서 가져오기)
        
        studio.setStudioName(requestDTO.getStudioName());
        studio.setStudioBeginningTime(requestDTO.getStudioBeginningTime());
        studio.setStudioEndTime(requestDTO.getStudioEndTime());
        studio.setStudioTelephoneNumber(requestDTO.getStudioTelephoneNumber());
        studio.setStudioAddress(requestDTO.getStudioAddress());
        studio.setStudioDetailAddress(requestDTO.getStudioDetailAddress());
        studio.setStudioStatusCode(isTemp ? "studio_status_02" : "studio_status_01");
        
        int count = studioMapper.insertStudio(studio); // useGeneratedKeys로 studioSn 자동 세팅
        if(count > 0) log.info("스튜디오 등록 수 : {}", count);
        
        // 2. 생성된 ID 확인
        Long studioSn = studio.getStudioSn();
        if (studioSn == null) throw new CustomException(ErrorCode.DATABASE_ERROR);
        
        // 3. Room들 저장
        if (requestDTO.getRooms() != null && !requestDTO.getRooms().isEmpty()) {
            for (RoomRequestDTO roomDTO : requestDTO.getRooms()) {
                StudioRoom room = new StudioRoom();
                // 3-1. Room 저장
                room.setStudioSn(studioSn);
                room.setRoomName(roomDTO.getRoomName());
                room.setRoomContent(roomDTO.getRoomContent());
                room.setArea(roomDTO.getArea());
                room.setRoomSeparationCode(roomDTO.getRoomSeparationCode());
                room.setHourUnitPrice(roomDTO.getHourUnitPrice());
                room.setMinimumReservationHourBlock(roomDTO.getMinimumReservationHourBlock());
                
                count = studioMapper.insertRoom(room);  // useGeneratedKeys로 roomSn 자동 세팅
                if(count > 0) log.info("방 등록 수 : {}", count);
                
                // 3-2. Room의 이미지 저장
                Long roomSn = room.getRoomSn();
                if (roomSn == null) {
                    throw new CustomException(ErrorCode.DATABASE_ERROR);
                }
                
                if (roomDTO.getImages() != null && !roomDTO.getImages().isEmpty()) {
                    List<String> fileNos = fileService.saveFiles(
                        roomDTO.getImages(),           // 업로드된 파일들
                        String.valueOf(roomSn),        // 대상 ID (roomSn)
                        "STUDIOROOM",                  // 테이블명
                        "COMMON"					   // 타입 코드
                    );
                    
                    log.info("방 {}의 이미지 {}개 저장 완료", roomSn, fileNos.size());
                }
            }
        }
        
        // 4. Facility들 저장
        if (requestDTO.getFacilityCodes() != null && !requestDTO.getFacilityCodes().isEmpty()) {
            for (String facilityCode : requestDTO.getFacilityCodes()) {
                StudioFacility facility = new StudioFacility();

                facility.setStudioSn(studioSn);	
                facility.setStudioFacilityCode(facilityCode);
                
                count = studioMapper.insertFacility(facility);
                if(count > 0) log.info("스튜디오 시설 등록 수 : {}", count);
            }
        }
        
        // 5. Response DTO로 변환
        return convertToResponseDTO(studioSn);
    }
    
    /**
     * Entity → Response DTO 변환
     */
    private StudioResponseDTO convertToResponseDTO(Long studioSn) {
        // 1. Studio 조회
        Studio studio = studioMapper.getStudioInfoById(studioSn);
        
        // 2. Room 리스트 조회
        List<StudioRoom> rooms = studioMapper.getStudioRoomsInfoById(studioSn);
        
        // 3. Facility 리스트 조회
        List<StudioFacility> facilities = studioMapper.getStudioFacilitiesInfoById(studioSn);
    	
        // DTO 변환
        List<RoomResponseDTO> roomDTOs = rooms.stream()
            .map(room -> new RoomResponseDTO(
	            room.getRoomSn(),
	            room.getRoomName(),
	            room.getRoomContent(),
	            room.getArea(),
	            room.getRoomSeparationCode(),
	            room.getHourUnitPrice(),
	            room.getMinimumReservationHourBlock()
    		))
            .toList();
            
        List<String> facilityCodes = facilities.stream()
            .map(StudioFacility::getStudioFacilityCode)
            .toList();
        
        return new StudioResponseDTO(
	        studio.getStudioSn(),
	        studio.getStudioName(),
	        studio.getStudioBeginningTime(),
	        studio.getStudioEndTime(),
	        studio.getStudioTelephoneNumber(),
	        studio.getStudioAddress(),
	        studio.getStudioDetailAddress(),
	        studio.getStudioStatusCode(),
	        roomDTOs,
	        facilityCodes        		
		);
    	
    }
    
    /**
     * 임시저장 조회
     */
    public StudioResponseDTO getTempStudio(Long mbrId) {
        // 1. 해당 유저의 임시저장(TEMP) 스튜디오 조회
        Studio tempStudio = studioMapper.getTempByMbrId(mbrId);
        
        if (tempStudio == null) {
            return null;
        }
        
        // 2. Response DTO 변환 (3번 분리 조회)
        return convertToResponseDTO(tempStudio.getStudioSn());
    }
    
    /**
     * 임시저장 수정
     * @param complete true면 확정 전환, false면 임시저장 유지
     */
    @Transactional
    public StudioResponseDTO updateTempStudio(Long studioSn, StudioRequestDTO studioRequestDTO, boolean complete) {
        // 1. 기존 스튜디오 조회 및 임시저장 여부 확인
        Studio studio = studioMapper.getStudioInfoById(studioSn);
        if (studio == null) {
            throw new IllegalArgumentException("존재하지 않는 스튜디오입니다.");
        }
        
        // TEMP 상태인지 확인
        if (!"studio_status_02".equals(studio.getStudioStatusCode())) {
            throw new IllegalStateException("임시저장 상태의 스튜디오만 수정 가능합니다.");
        }
        
        // 2. 기존 방 삭제
        studioMapper.deleteRoomsById(studioSn);
        
        // 3. 기존 시설 삭제
        studioMapper.deleteFacilitiesById(studioSn);
        
        // 4. 스튜디오 기본 정보 업데이트
        studio.setStudioName(studioRequestDTO.getStudioName());
        studio.setStudioTelephoneNumber(studioRequestDTO.getStudioTelephoneNumber());
        studio.setStudioBeginningTime(studioRequestDTO.getStudioBeginningTime());
        studio.setStudioEndTime(studioRequestDTO.getStudioEndTime());
        studio.setStudioAddress(studioRequestDTO.getStudioAddress());
        studio.setStudioDetailAddress(studioRequestDTO.getStudioDetailAddress());

        studio.setStudioStatusCode(complete ? "studio_status_01" : "studio_status_02");
        
        studioMapper.updateStudio(studio);
        
        // 5. 새로운 방 정보 저장
        List<StudioRoom> savedRooms = new ArrayList<>();
        if (studioRequestDTO.getRooms() != null) {
            for (RoomRequestDTO roomDTO : studioRequestDTO.getRooms()) {
                StudioRoom room = new StudioRoom();
                room.setStudioSn(studioSn);
                room.setRoomName(roomDTO.getRoomName());
                room.setRoomContent(roomDTO.getRoomContent());
                room.setArea(roomDTO.getArea());
                room.setRoomSeparationCode(roomDTO.getRoomSeparationCode());
                room.setHourUnitPrice(roomDTO.getHourUnitPrice());
                room.setMinimumReservationHourBlock(roomDTO.getMinimumReservationHourBlock());
                
                studioMapper.insertRoom(room);
                
                // 방 이미지 저장
                if (roomDTO.getImages() != null && !roomDTO.getImages().isEmpty()) {
                    fileService.saveFiles(
                    		roomDTO.getImages()
                    		, String.valueOf(room.getRoomSn())
                    		, "STUDIOROOM"
                    		, "COMMON"
                    	);
                }
                
                savedRooms.add(room);
            }
        }
        
        // 6. 새로운 시설 정보 저장
        if (studioRequestDTO.getFacilityCodes() != null) {
            for (String facilityCode : studioRequestDTO.getFacilityCodes()) {
                StudioFacility facility = new StudioFacility();
                facility.setStudioSn(studioSn);
                facility.setStudioFacilityCode(facilityCode);
                studioMapper.insertFacility(facility);
            }
        }
        
        // 6. 새로운 시설 정보 저장
        if (studioRequestDTO.getFacilityCodes() != null) {
            for (String facilityCode : studioRequestDTO.getFacilityCodes()) {
                StudioFacility facility = new StudioFacility();
                facility.setStudioSn(studioSn);
                facility.setStudioFacilityCode(facilityCode);
                studioMapper.insertFacility(facility);
            }
        }
        
        // 7. 응답 DTO 생성
        List<RoomResponseDTO> roomResponseList = savedRooms.stream()
            .map(room -> new RoomResponseDTO(
                room.getRoomSn(),
                room.getRoomName(),
                room.getRoomContent(),
                room.getArea(),
                room.getRoomSeparationCode(),
                room.getHourUnitPrice(),
                room.getMinimumReservationHourBlock()
            ))
            .collect(Collectors.toList());
        
        return new StudioResponseDTO(
            studio.getStudioSn(),
            studio.getStudioName(),
            studio.getStudioBeginningTime(),
            studio.getStudioEndTime(),
            studio.getStudioTelephoneNumber(),
            studio.getStudioAddress(),
            studio.getStudioDetailAddress(),
            studio.getStudioStatusCode(),
            roomResponseList,
            studioRequestDTO.getFacilityCodes()
        );
    }

    
    /**
     * 임시저장 삭제
     */
    public void deleteTempStudio(Long studioSn) {
        // 1. 스튜디오 존재 여부 확인
        Studio studio = studioMapper.getStudioInfoById(studioSn);
        if (studio == null) {
            throw new IllegalArgumentException("존재하지 않는 스튜디오입니다.");
        }
        
        // 2. TEMP 상태인지 확인
        if (!"studio_status_02".equals(studio.getStudioStatusCode())) {
            throw new IllegalStateException("임시저장 상태의 스튜디오만 삭제 가능합니다.");
        }
        
        // 3. 방 삭제
        studioMapper.deleteRoomsById(studioSn);
        
        // 4. 시설 삭제
        studioMapper.deleteFacilitiesById(studioSn);
        
        // 5. 스튜디오 삭제
        studioMapper.deleteFacilitiesById(studioSn);
    }
    
}
