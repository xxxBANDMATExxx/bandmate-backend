package com.bandmate.studio.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bandmate.commoncode.entity.CommonCode;
import com.bandmate.commoncode.entity.GroupCode;
import com.bandmate.commoncode.mapper.CommonCodeMapper;
import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;
import com.bandmate.file.dto.FileResponseDTO;
import com.bandmate.file.service.FileService;
import com.bandmate.studio.dto.studio.RoomRequestDTO;
import com.bandmate.studio.dto.studio.RoomResponseDTO;
import com.bandmate.studio.dto.studio.StudioRequestDTO;
import com.bandmate.studio.dto.studio.StudioResponseDTO;
import com.bandmate.studio.entity.Reservation;
import com.bandmate.studio.entity.Studio;
import com.bandmate.studio.entity.StudioFacility;
import com.bandmate.studio.entity.StudioRoom;
import com.bandmate.studio.mapper.ReservationMapper;
import com.bandmate.studio.mapper.StudioMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Transactional
@Slf4j
@RequiredArgsConstructor
@Service
public class StudioService {

    private final FileService fileService;
    private final StudioMapper studioMapper;
    private final ReservationMapper reservationMapper;
    private final CommonCodeMapper commonCodeMapper;

    private List<CommonCode> regionCodeCache = null;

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
        
        String regionCode = convertAddressToRegionCode(requestDTO.getStudioAddress());
        studio.setRegionCode(regionCode);
        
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
     * 스튜디오 삭제 (통합)
     */
    @Transactional
    public void deleteStudio(Long studioSn, Long memberId) {
        // 1. 검증
        Studio studio = studioMapper.getStudioInfoById(studioSn);
        
        if (studio == null) {
            throw new IllegalArgumentException("존재하지 않는 스튜디오입니다.");
        }
        
        // 본인 확인
        if (!studio.getMbrId().equals(memberId)) {
            throw new IllegalArgumentException("본인의 스튜디오만 수정/삭제할 수 있습니다.");
        }        
        
        // 2. 기존 데이터 삭제 (파일 포함)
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
        
        studioMapper.deleteRooms(studioSn);
        studioMapper.deleteFacilities(studioSn);
        
        // 3. 스튜디오 삭제
        studioMapper.deleteStudioById(studioSn);
        
        log.info("스튜디오 {} 삭제 완료", studioSn);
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

    /**
     * 스튜디오 업데이트(저장된 스튜디오 -> 수정 / 임시저장 -> 확정 / 임시저장 -> 임시저장)
     */
    public StudioResponseDTO editStudio(
            Long studioSn, 
            StudioRequestDTO requestDTO, 
            Long memberId, 
            boolean isTemp) {
        
        // 1. 스튜디오 조회 및 권한 검증
        Studio studio = studioMapper.getStudioInfoById(studioSn);
        if (studio == null) {
            throw new IllegalArgumentException("존재하지 않는 스튜디오입니다.");
        }
        if (!studio.getMbrId().equals(memberId)) {
            throw new IllegalArgumentException("본인의 스튜디오만 수정할 수 있습니다.");
        }
        
        // 2. 스튜디오 기본 정보 업데이트
        studio.setStudioName(requestDTO.getStudioName());
        studio.setStudioTelephoneNumber(requestDTO.getStudioTelephoneNumber());
        studio.setStudioBeginningTime(requestDTO.getStudioBeginningTime());
        studio.setStudioEndTime(requestDTO.getStudioEndTime());
        studio.setStudioAddress(requestDTO.getStudioAddress());
        studio.setStudioDetailAddress(requestDTO.getStudioDetailAddress());
        studio.setStudioStatusCode(isTemp ? "studio_status_02" : "studio_status_01");
        
        String regionCode = convertAddressToRegionCode(requestDTO.getStudioAddress());
        studio.setRegionCode(regionCode);
        
        studioMapper.updateStudio(studio);
        log.info("스튜디오 기본 정보 업데이트 완료: studioSn={}", studioSn);
        
        // 3. 방 처리 (비교 후 차이만 처리)
        List<StudioRoom> existingRooms = studioMapper.getStudioRoomsInfoById(studioSn);
        List<Long> requestRoomSns = new ArrayList<>();
        
        if (requestDTO.getRooms() != null && !requestDTO.getRooms().isEmpty()) {
            for (RoomRequestDTO roomDTO : requestDTO.getRooms()) {
                if (roomDTO.getRoomSn() != null) {
                    // 기존 방 업데이트
                    requestRoomSns.add(roomDTO.getRoomSn());
                    
                    StudioRoom existingRoom = existingRooms.stream()
                        .filter(r -> r.getRoomSn().equals(roomDTO.getRoomSn()))
                        .findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 방입니다."));
                    
                    // 예약 체크
                    List<Reservation> reservations = reservationMapper.getActiveReservationsByRoomSnAndDate(roomDTO.getRoomSn(), null);
                    boolean hasReservations = !reservations.isEmpty();
                    
                    if (hasReservations) {
                        // 예약 있으면: 최소 예약 시간 변경 불가
                        if (!existingRoom.getMinimumReservationHourBlock().equals(
                                roomDTO.getMinimumReservationHourBlock())) {
                            throw new IllegalStateException(
                                existingRoom.getRoomName() + "은(는) 예약이 있어 최소 예약 시간을 변경할 수 없습니다.");
                        }
                    }
                    
                    // 방 정보 업데이트
                    existingRoom.setRoomName(roomDTO.getRoomName());
                    existingRoom.setRoomContent(roomDTO.getRoomContent());
                    existingRoom.setArea(roomDTO.getArea());
                    existingRoom.setRoomSeparationCode(roomDTO.getRoomSeparationCode());
                    existingRoom.setHourUnitPrice(roomDTO.getHourUnitPrice());
                    existingRoom.setMinimumReservationHourBlock(roomDTO.getMinimumReservationHourBlock());
                    
                    studioMapper.updateRoom(existingRoom);
                    log.info("방 업데이트 완료: roomSn={}", existingRoom.getRoomSn());
                    
                    // 이미지 처리 (삭제 요청된 것만 삭제)
                    if (roomDTO.getDeleteImages() != null && !roomDTO.getDeleteImages().isEmpty()) {
                        for (String fileIdx : roomDTO.getDeleteImages()) {
                            fileService.deleteFileById(fileIdx);
                        }
                        log.info("방 이미지 삭제 완료: roomSn={}, count={}", 
                                 existingRoom.getRoomSn(), roomDTO.getDeleteImages().size());
                    }
                    
                    // 새 이미지 추가
                    if (roomDTO.getNewImages() != null && !roomDTO.getNewImages().isEmpty()) {
                        fileService.saveFiles(
                            roomDTO.getNewImages(),
                            String.valueOf(roomDTO.getRoomSn()),
                            "STUDIOROOM",
                            "COMMON"
                        );
                        log.info("방 이미지 추가 완료: roomSn={}, count={}", 
                                 existingRoom.getRoomSn(), roomDTO.getNewImages().size());
                    }
                    
                } else {
                    // 새 방 추가
                    StudioRoom newRoom = new StudioRoom();
                    newRoom.setStudioSn(studioSn);
                    newRoom.setRoomName(roomDTO.getRoomName());
                    newRoom.setRoomContent(roomDTO.getRoomContent());
                    newRoom.setArea(roomDTO.getArea());
                    newRoom.setRoomSeparationCode(roomDTO.getRoomSeparationCode());
                    newRoom.setHourUnitPrice(roomDTO.getHourUnitPrice());
                    newRoom.setMinimumReservationHourBlock(roomDTO.getMinimumReservationHourBlock());
                    
                    studioMapper.insertRoom(newRoom);
                    log.info("새 방 추가 완료: roomSn={}", newRoom.getRoomSn());
                    
                    // 새 방 이미지 저장
                    if (roomDTO.getNewImages() != null && !roomDTO.getNewImages().isEmpty()) {
                        fileService.saveFiles(
                            roomDTO.getNewImages(),
                            String.valueOf(newRoom.getRoomSn()),
                            "STUDIOROOM",
                            "COMMON"
                        );
                    }
                }
            }
        }
        
        // 4. 삭제된 방 처리 (요청에 없는 기존 방)
        for (StudioRoom existingRoom : existingRooms) {
            if (!requestRoomSns.contains(existingRoom.getRoomSn())) {
                // 예약 체크
                List<Reservation> reservations = reservationMapper.getActiveReservationsByRoomSnAndDate(existingRoom.getRoomSn(), null);
                if (!reservations.isEmpty()) {
                    throw new IllegalStateException(
                        existingRoom.getRoomName() + "은(는) 예약이 있어 삭제할 수 없습니다.");
                }
                
                // 방 파일 삭제
                fileService.deleteFilesByTarget(String.valueOf(existingRoom.getRoomSn()), "STUDIOROOM");
                
                // 방 삭제
                studioMapper.deleteRoomById(existingRoom.getRoomSn());
                log.info("방 삭제 완료: roomSn={}", existingRoom.getRoomSn());
            }
        }
        
        // 5. 시설 처리 (기존 시설과 비교)
        List<StudioFacility> existingFacilities = studioMapper.getStudioFacilitiesInfoById(studioSn);
        List<String> existingFacilityCodes = existingFacilities.stream()
            .map(StudioFacility::getStudioFacilityCode)
            .collect(Collectors.toList());
        
        List<String> requestFacilityCodes = (requestDTO.getFacilityCodes() != null) 
            ? requestDTO.getFacilityCodes() 
            : new ArrayList<>();
        
        // 삭제할 시설 (기존에는 있었는데 요청에 없음)
        for (String existingCode : existingFacilityCodes) {
            if (!requestFacilityCodes.contains(existingCode)) {
                studioMapper.deleteFacilityById(studioSn, existingCode);
                log.info("시설 삭제: studioSn={}, facilityCode={}", studioSn, existingCode);
            }
        }
        
        // 추가할 시설 (요청에는 있는데 기존에 없음)
        for (String requestCode : requestFacilityCodes) {
            if (!existingFacilityCodes.contains(requestCode)) {
                StudioFacility facility = new StudioFacility();
                facility.setStudioSn(studioSn);
                facility.setStudioFacilityCode(requestCode);
                studioMapper.insertFacility(facility);
                log.info("시설 추가: studioSn={}, facilityCode={}", studioSn, requestCode);
            }
        }
        
        return convertToResponseDTO(studioSn);
    }
    
    /**
     * 단일 방 정보 조회
     */
	public RoomResponseDTO getRoomById(Long roomSn) {

        StudioRoom room = studioMapper.getStudioRoomInfoById(roomSn);
        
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
	}
    
    // ============================================
    // 🔧 Private 공통 메서드들
    // ============================================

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
                if (roomDTO.getNewImages() != null && !roomDTO.getNewImages().isEmpty()) {
                    List<String> fileNos = fileService.saveFiles(
                        roomDTO.getNewImages(),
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
            studio.getRegionCode(),
            roomDTOs,
            facilityCodes
        );
    }
    
    // ============================================
    // 지역코드 변환 관련 메서드
    // ============================================
    
    /**
     * 지역코드 조회 (캐싱)
     */
    private List<CommonCode> getRegionCodes() {
        if (regionCodeCache == null) {
            // ✅ GroupCode 목록 조회
            List<GroupCode> groupCodes = commonCodeMapper.getCommonCodesByGroupCode(
                Arrays.asList("comm_group_06")
            );
            
            // ✅ GroupCode에서 CommonCode 목록 추출
            if (!groupCodes.isEmpty()) {
                regionCodeCache = groupCodes.get(0).getCommonCodeList();
                log.info("✅ 지역코드 캐시 로드 완료: {}개", regionCodeCache.size());
            } else {
                regionCodeCache = List.of(); // 빈 리스트
                log.warn("⚠️ 지역코드 그룹 조회 실패");
            }
        }
        return regionCodeCache;
    }
    
    /**
     * 주소 → 지역코드 변환
     * 
     * 예시:
     * - "서울 종로구 돈화문로5길 28-5" → region_cd_1111
     * - "경기 김포시 사우로 3-12" → region_cd_41??
     * 
     * @param address 도로명 주소
     * @return 지역코드 (매칭 실패 시 null)
     */
    private String convertAddressToRegionCode(String address) {
        if (address == null || address.trim().isEmpty()) {
            return null;
        }
        
        List<CommonCode> regionCodes = getRegionCodes();
        
        if (regionCodes.isEmpty()) {
            log.warn("⚠️ 지역코드 캐시가 비어있습니다");
            return null;
        }
        
        // 길이순 정렬 (긴 것부터 = 소분류 우선)
        List<CommonCode> sortedCodes = regionCodes.stream()
            .sorted((a, b) -> Integer.compare(
                b.getCommonCodeDetailName().length(), 
                a.getCommonCodeDetailName().length()
            ))
            .collect(Collectors.toList());
        
        // 매칭
        for (CommonCode code : sortedCodes) {
            String regionName = code.getCommonCodeDetailName(); // "서울 종로구"
            
            if (address.contains(regionName)) {
                log.info("✅ 주소 변환 성공: '{}' → '{}' ({})", 
                         address, code.getCommonCodeDetailCode(), regionName);
                return code.getCommonCodeDetailCode(); // region_cd_1111
            }
        }
        
        log.warn("⚠️ 주소 변환 실패: '{}'", address);
        return null;
    }
    
}