package com.bandmate.studio.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;
import com.bandmate.file.dto.FileResponseDTO;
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

    // ============================================
    // 📌 Public API 메서드들
    // ============================================

    /**
     * 스튜디오 생성 (임시저장 or 완료)
     */
    public StudioResponseDTO createStudio(StudioRequestDTO requestDTO, Long memberId, boolean isTemp) {
        
        Studio studio = new Studio();
        studio.setMbrId(memberId);
        studio.setStudioName(requestDTO.getStudioName());
        studio.setStudioBeginningTime(requestDTO.getStudioBeginningTime());
        studio.setStudioEndTime(requestDTO.getStudioEndTime());
        studio.setStudioTelephoneNumber(requestDTO.getStudioTelephoneNumber());
        studio.setStudioAddress(requestDTO.getStudioAddress());
        studio.setStudioDetailAddress(requestDTO.getStudioDetailAddress());
        studio.setStudioStatusCode(isTemp ? "studio_status_02" : "studio_status_01");
        
        int count = studioMapper.insertStudio(studio);
        if(count > 0) log.info("스튜디오 등록 수 : {}", count);
        
        Long studioSn = studio.getStudioSn();
        if (studioSn == null) throw new CustomException(ErrorCode.DATABASE_ERROR);
        
        // 방 & 시설 저장
        saveRoomsAndFacilities(studioSn, requestDTO);
        
        return convertToResponseDTO(studioSn);
    }

    /**
     * 임시저장 조회
     */
    public StudioResponseDTO getTempStudio(Long memberId) {
        Studio tempStudio = studioMapper.getTempByMbrId(memberId);
        
        if (tempStudio == null) {
            return null;
        }
        
        return convertToResponseDTO(tempStudio.getStudioSn());
    }

    /**
     * 임시저장 수정
     */
    public StudioResponseDTO updateTempStudio(Long studioSn, StudioRequestDTO dto, Long memberId, boolean complete) {
        String newStatus = complete ? "studio_status_01" : "studio_status_02";
        return updateStudio(studioSn, dto, memberId, true, newStatus);
    }

    /**
     * 임시저장 삭제
     */
    public void deleteTempStudio(Long studioSn, Long memberId) {
        deleteStudio(studioSn, memberId, true);
    }

    /**
     * 확정 스튜디오 수정
     */
    public StudioResponseDTO updateConfirmedStudio(Long studioSn, StudioRequestDTO dto, Long memberId) {
        return updateStudio(studioSn, dto, memberId, false, null);
    }

    /**
     * 확정 스튜디오 삭제
     */
    public void deleteConfirmedStudio(Long studioSn, Long memberId) {
        deleteStudio(studioSn, memberId, false);
    }

    /**
     * 내 스튜디오 목록 조회
     */
    public List<StudioResponseDTO> getMyStudios(Long memberId) {
        List<Studio> studios = studioMapper.getStudiosByMbrId(memberId);
        
        if (studios == null || studios.isEmpty()) {
            return new ArrayList<>();
        }
        
        return studios.stream()
            .map(studio -> convertToResponseDTO(studio.getStudioSn()))
            .collect(Collectors.toList());
    }

    /**
     * 스튜디오 상세 조회
     */
    public StudioResponseDTO getStudioById(Long studioSn, Long memberId) {
        Studio studio = studioMapper.getStudioInfoById(studioSn);
        if (studio == null) {
            throw new IllegalArgumentException("존재하지 않는 스튜디오입니다.");
        }
        
        // 본인 스튜디오만 조회 가능
        if (!studio.getMbrId().equals(memberId)) {
            throw new IllegalArgumentException("본인의 스튜디오만 조회할 수 있습니다.");
        }
        
        return convertToResponseDTO(studioSn);
    }

    // ============================================
    // 🔧 Private 공통 메서드들
    // ============================================

    /**
     * 스튜디오 수정 (통합)
     */
    @Transactional
    private StudioResponseDTO updateStudio(
            Long studioSn, 
            StudioRequestDTO studioRequestDTO, 
            Long memberId,
            boolean isTemp,
            String newStatus) {
        
        // 1. 검증
        Studio studio = validateAndGetStudio(studioSn, memberId, isTemp);
        
        // 2. 기존 데이터 삭제 (파일 포함)
        deleteExistingData(studioSn);
        
        // 3. 스튜디오 기본 정보 업데이트
        updateStudioBasicInfo(studio, studioRequestDTO);
        
        // 4. 상태 업데이트
        if (isTemp && newStatus != null) {
            studio.setStudioStatusCode(newStatus);
        }
        
        studioMapper.updateStudio(studio);
        
        // 5. 방 & 시설 저장
        saveRoomsAndFacilities(studioSn, studioRequestDTO);
        
        return convertToResponseDTO(studioSn);
    }

    /**
     * 스튜디오 삭제 (통합)
     */
    @Transactional
    private void deleteStudio(Long studioSn, Long memberId, boolean isTemp) {
        // 1. 검증
        validateAndGetStudio(studioSn, memberId, isTemp);
        
        // 2. 기존 데이터 삭제 (파일 포함)
        deleteExistingData(studioSn);
        
        // 3. 스튜디오 삭제
        studioMapper.deleteStudioById(studioSn);
        
        log.info("스튜디오 {} 삭제 완료", studioSn);
    }

    /**
     * 스튜디오 검증 (공통)
     */
    private Studio validateAndGetStudio(Long studioSn, Long memberId, boolean isTemp) {
        Studio studio = studioMapper.getStudioInfoById(studioSn);
        
        if (studio == null) {
            throw new IllegalArgumentException("존재하지 않는 스튜디오입니다.");
        }
        
        // 본인 확인
        if (!studio.getMbrId().equals(memberId)) {
            throw new IllegalArgumentException("본인의 스튜디오만 수정/삭제할 수 있습니다.");
        }
        
        // 상태 확인
        String expectedStatus = isTemp ? "studio_status_02" : "studio_status_01";
        String statusType = isTemp ? "임시저장" : "확정된";
        
        if (!expectedStatus.equals(studio.getStudioStatusCode())) {
            throw new IllegalStateException(statusType + " 스튜디오만 처리 가능합니다.");
        }
        
        return studio;
    }

    /**
     * 기존 데이터 삭제 (공통)
     */
    private void deleteExistingData(Long studioSn) {
        // 1. 방 파일 삭제
        List<StudioRoom> oldRooms = studioMapper.getStudioRoomsInfoById(studioSn);
        for (StudioRoom room : oldRooms) {
            try {
                fileService.deleteFilesByTarget(
                    String.valueOf(room.getRoomSn()), 
                    "STUDIOROOM"
                );
                log.info("방 {}의 파일 삭제 완료", room.getRoomSn());
            } catch (Exception e) {
                log.error("방 {}의 파일 삭제 실패: {}", room.getRoomSn(), e.getMessage());
            }
        }
        
        // 2. DB 데이터 삭제
        studioMapper.deleteRoomsById(studioSn);
        studioMapper.deleteFacilitiesById(studioSn);
    }

    /**
     * 스튜디오 기본 정보 업데이트 (공통)
     */
    private void updateStudioBasicInfo(Studio studio, StudioRequestDTO dto) {
        studio.setStudioName(dto.getStudioName());
        studio.setStudioTelephoneNumber(dto.getStudioTelephoneNumber());
        studio.setStudioBeginningTime(dto.getStudioBeginningTime());
        studio.setStudioEndTime(dto.getStudioEndTime());
        studio.setStudioAddress(dto.getStudioAddress());
        studio.setStudioDetailAddress(dto.getStudioDetailAddress());
    }

    /**
     * 방 & 시설 저장 (공통)
     */
    private void saveRoomsAndFacilities(Long studioSn, StudioRequestDTO dto) {
        // 1. 방 저장
        if (dto.getRooms() != null && !dto.getRooms().isEmpty()) {
            for (RoomRequestDTO roomDTO : dto.getRooms()) {
                StudioRoom room = new StudioRoom();
                room.setStudioSn(studioSn);
                room.setRoomName(roomDTO.getRoomName());
                room.setRoomContent(roomDTO.getRoomContent());
                room.setArea(roomDTO.getArea());
                room.setRoomSeparationCode(roomDTO.getRoomSeparationCode());
                room.setHourUnitPrice(roomDTO.getHourUnitPrice());
                room.setMinimumReservationHourBlock(roomDTO.getMinimumReservationHourBlock());
                
                int count = studioMapper.insertRoom(room);
                if(count > 0) log.info("방 등록 수 : {}", count);
                
                Long roomSn = room.getRoomSn();
                if (roomSn == null) {
                    throw new CustomException(ErrorCode.DATABASE_ERROR);
                }
                
                // 방 이미지 저장
                if (roomDTO.getImages() != null && !roomDTO.getImages().isEmpty()) {
                    List<String> fileNos = fileService.saveFiles(
                        roomDTO.getImages(),
                        String.valueOf(roomSn),
                        "STUDIOROOM",
                        "COMMON"
                    );
                    log.info("방 {}의 이미지 {}개 저장 완료", roomSn, fileNos.size());
                }
            }
        }
        
        // 2. 시설 저장
        if (dto.getFacilityCodes() != null && !dto.getFacilityCodes().isEmpty()) {
            for (String facilityCode : dto.getFacilityCodes()) {
                StudioFacility facility = new StudioFacility();
                facility.setStudioSn(studioSn);
                facility.setStudioFacilityCode(facilityCode);
                
                int count = studioMapper.insertFacility(facility);
                if(count > 0) log.info("스튜디오 시설 등록 수 : {}", count);
            }
        }
    }

    /**
     * Entity → Response DTO 변환 (공통)
     */
    private StudioResponseDTO convertToResponseDTO(Long studioSn) {
        // 1. Studio 조회
        Studio studio = studioMapper.getStudioInfoById(studioSn);
        
        // 2. Room 리스트 조회
        List<StudioRoom> rooms = studioMapper.getStudioRoomsInfoById(studioSn);
        
        // 3. Facility 리스트 조회
        List<StudioFacility> facilities = studioMapper.getStudioFacilitiesInfoById(studioSn);
        
        // 4. DTO 변환
        List<RoomResponseDTO> roomDTOs = rooms.stream()
            .map(room -> {
                // 각 방의 이미지 조회
                List<FileResponseDTO> images = fileService.getFilesByTarget(
                    String.valueOf(room.getRoomSn()), 
                    "STUDIOROOM"
                );
                
                return new RoomResponseDTO(
                    room.getRoomSn(),
                    room.getRoomName(),
                    room.getRoomContent(),
                    room.getArea(),
                    room.getRoomSeparationCode(),
                    room.getHourUnitPrice(),
                    room.getMinimumReservationHourBlock(),
                    images
                );
            })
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
}