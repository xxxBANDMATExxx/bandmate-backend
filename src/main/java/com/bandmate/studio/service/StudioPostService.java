package com.bandmate.studio.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bandmate.file.dto.FileResponseDTO;
import com.bandmate.file.service.FileService;
import com.bandmate.studio.dto.studio.RoomResponseDTO;
import com.bandmate.studio.dto.studioPost.StudioPostCreateRequestDTO;
import com.bandmate.studio.dto.studioPost.StudioPostResponseDTO;
import com.bandmate.studio.dto.studioPost.StudioPostsRequestDTO;
import com.bandmate.studio.dto.studioPost.StudioPostsResponseDTO;
import com.bandmate.studio.entity.CommonBoard;
import com.bandmate.studio.entity.Studio;
import com.bandmate.studio.entity.StudioBoard;
import com.bandmate.studio.entity.StudioRoom;
import com.bandmate.studio.mapper.StudioMapper;
import com.bandmate.studio.mapper.StudioPostMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Transactional
@Slf4j
@RequiredArgsConstructor
@Service
public class StudioPostService {

    private final StudioMapper studioMapper;
    private final StudioPostMapper studioPostMapper;
    private final FileService fileService;
    
    /**
     * 스튜디오 게시글 작성
     */
    public Long writeStudioPost(StudioPostCreateRequestDTO dto, Long memberId) {
        
        // 1. 스튜디오 검증 (본인 스튜디오만 게시 가능)
        Studio studio = studioMapper.getStudioInfoById(dto.getStudioSn());
        if (studio == null) {
            throw new IllegalArgumentException("존재하지 않는 스튜디오입니다.");
        }
        if (!studio.getMbrId().equals(memberId)) {
            throw new IllegalArgumentException("본인의 스튜디오만 게시할 수 있습니다.");
        }
        
        // 2. 방 타입 분석 → BBS_SE_CD 자동 결정
        String bbsSeCode = determineBbsSeCode(dto.getStudioSn());
        
        // 3. COMTNBBS 등록
        CommonBoard commonBoard = new CommonBoard();
        commonBoard.setPostTitle(dto.getTitle());
        commonBoard.setPostContent(dto.getContent());
        commonBoard.setWriterMemberId(memberId);
        commonBoard.setBoardSeparationCode(bbsSeCode);
        studioPostMapper.writePost(commonBoard);
        
        // 4. STUDIOBBS 등록
        StudioBoard studioBoard = new StudioBoard();
        studioBoard.setPostNo(commonBoard.getPostNo());
        studioBoard.setStudioSn(studio.getStudioSn());
        studioBoard.setReservationBeginningTime(dto.getReservableBeginningTime());
        studioBoard.setReservationEndTime(dto.getReservableEndTime());
        studioPostMapper.writeStudioBbs(studioBoard);
        
        log.info("스튜디오 게시글 등록 완료: postNo={}, studioSn={}", commonBoard.getPostNo(), dto.getStudioSn());
         
        return commonBoard.getPostNo();
        
    }
    
    /**
     * 스튜디오 게시글 목록 조회
     */
    public List<StudioPostsResponseDTO> getStudioPosts(StudioPostsRequestDTO requestDTO) {
        
        // 1. 로그 출력 (요청 확인)
        log.info("스튜디오 게시글 목록 조회 시작");
        log.info("검색 조건 - searchType: {}, keyword: {}", 
                 requestDTO.getSearchType(), requestDTO.getKeyword());
        log.info("필터 조건 - type: {}, region: {}", 
                 requestDTO.getType(), requestDTO.getRegion());
        
        // 2. 지역 필터가 있으면 변환 처리
        List<String> regionCodeList = null;
        
        if (requestDTO.getRegion() != null && !requestDTO.getRegion().trim().isEmpty()) {
            // 2-1. 콤마로 분리 ("1100,2600" → ["1100", "2600"])
            String[] regionArray = requestDTO.getRegion().split(",");
            
            // 2-2. 앞뒤 공백 제거 후 리스트로 변환
            regionCodeList = new ArrayList<>();
            for (String code : regionArray) {
                String trimmedCode = code.trim();
                if (!trimmedCode.isEmpty()) {
                    regionCodeList.add(trimmedCode);
                }
            }
            
            log.info("지역 필터 변환 완료: {} → {}", requestDTO.getRegion(), regionCodeList);
        }
        
        // 3. Mapper 호출용 DTO 생성
        StudioPostsRequestDTO mapperRequest = new StudioPostsRequestDTO();
        mapperRequest.setSearchType(requestDTO.getSearchType());
        mapperRequest.setKeyword(requestDTO.getKeyword());
        mapperRequest.setType(requestDTO.getType());
        mapperRequest.setRegion(requestDTO.getRegion());
        mapperRequest.setRegionList(regionCodeList);
        
        // 4. Mapper 호출
        List<StudioPostsResponseDTO> posts = studioPostMapper.getStudioPosts(mapperRequest);
        
        log.info("스튜디오 게시글 조회 완료: {}건", posts.size());
        
        // 5. 결과 반환
        return posts;
    }
    
    /**
     * 스튜디오 게시글 상세 조회
     * 
     * @param postNo 게시글 번호
     * @return 스튜디오 게시글 상세 정보
     */
    public StudioPostResponseDTO getStudioPostDetail(Long postNo) {
        log.info("=== 스튜디오 게시글 상세 조회 시작: postNo={}", postNo);
        
        // 1. 게시글 기본 정보 조회 (게시글 + 스튜디오 기본 + 작성자)
        StudioPostResponseDTO responseDTO = studioPostMapper.getStudioPostDetail(postNo);
        
        if (responseDTO == null) {
            log.error("게시글을 찾을 수 없음: postNo={}", postNo);
            throw new IllegalArgumentException("존재하지 않는 게시글입니다.");
        }
        
        Long studioSn = responseDTO.getStudioSn();
        log.info("스튜디오 정보 조회 완료: studioSn={}", studioSn);
        
        // 2. 방 목록 조회 (기존 로직 재사용)
        List<StudioRoom> rooms = studioMapper.getStudioRoomsInfoById(studioSn);
        List<RoomResponseDTO> roomDTOs = convertRoomsToDTO(rooms);
        log.info("방 목록 조회 완료: {} 개", roomDTOs.size());
        
        responseDTO.setRooms(roomDTOs);
        log.info("=== 스튜디오 게시글 상세 조회 완료: postNo={}", postNo);
        
        return responseDTO;
        
    }
    
    
    // ============================================
    // 🔧 Private 공통 메서드들
    // ============================================    
    
    /**
     * 방 타입 분석하여 게시글 타입 결정
     */
    private String determineBbsSeCode(Long studioSn) {
        List<StudioRoom> rooms = studioMapper.getStudioRoomsInfoById(studioSn);
        
        if (rooms == null || rooms.isEmpty()) {
            throw new IllegalStateException("스튜디오에 등록된 방이 없습니다.");
        }
        
        boolean hasRoomType01 = rooms.stream()
            .anyMatch(r -> "room_type_01".equals(r.getRoomSeparationCode()));
        boolean hasRoomType02 = rooms.stream()
            .anyMatch(r -> "room_type_02".equals(r.getRoomSeparationCode()));
        
        if (hasRoomType01 && hasRoomType02) {
            return "studio_post_type_03";  // 합주-연습실
        } else if (hasRoomType01) {
            return "studio_post_type_01";  // 합주실
        } else if (hasRoomType02) {
            return "studio_post_type_02";  // 연습실
        } else {
            throw new IllegalStateException("유효한 방 타입이 없습니다.");
        }
    }
	
    /**
     * 방 목록을 DTO로 변환 (기존 로직 재사용)
     */
    private List<RoomResponseDTO> convertRoomsToDTO(List<StudioRoom> rooms) {
        return rooms.stream()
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
    }
    
}
