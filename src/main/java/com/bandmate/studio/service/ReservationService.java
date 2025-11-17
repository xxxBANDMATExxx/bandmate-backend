package com.bandmate.studio.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;
import com.bandmate.studio.dto.AvailableTimeBlockDTO;
import com.bandmate.studio.dto.AvailableTimesResponseDTO;
import com.bandmate.studio.dto.BookerInfoDTO;
import com.bandmate.studio.dto.OperatingHoursDTO;
import com.bandmate.studio.dto.ReservationDetailResponseDTO;
import com.bandmate.studio.dto.ReservationRequestDTO;
import com.bandmate.studio.dto.ReservationResponseDTO;
import com.bandmate.studio.dto.RoomInfoDTO;
import com.bandmate.studio.dto.TimeBlockRequestDTO;
import com.bandmate.studio.dto.TimeBlockResponseDTO;
import com.bandmate.studio.entity.Reservation;
import com.bandmate.studio.entity.ReservationTimeDetail;
import com.bandmate.studio.entity.Studio;
import com.bandmate.studio.entity.StudioRoom;
import com.bandmate.studio.mapper.ReservationMapper;
import com.bandmate.studio.mapper.StudioMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Transactional
@Slf4j
@RequiredArgsConstructor
@Service
public class ReservationService {

    private final ReservationMapper reservationMapper;
    private final StudioMapper studioMapper;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    // ============================================
    // 📌 Public API 메서드들
    // ============================================

    /**
     * 예약 가능 시간 조회
     */
    public AvailableTimesResponseDTO getAvailableTimes(Long roomSn, String dateStr) {

    	log.info("=== getAvailableTimes 시작: roomSn={}, date={}", roomSn, dateStr);
    	// 1. 검증
        log.info("1. validateRoom 호출");
        StudioRoom room = validateRoom(roomSn);
        log.info("1. validateRoom 완료: {}", room.getRoomName());
        log.info("2. getStudioByRoomSn 호출");
        Studio studio = getStudioByRoomSn(roomSn);
        log.info("2. getStudioByRoomSn 완료: {}", studio.getStudioName());
        LocalDate date = parseDate(dateStr);
        
        // 2. 해당 날짜의 기존 예약 조회
        List<Reservation> existingReservations = reservationMapper.getActiveReservationsByRoomAndDate(roomSn, date);
        List<Long> reservationSns = existingReservations.stream()
            .map(Reservation::getReservationSn)
            .collect(Collectors.toList());
        
        List<ReservationTimeDetail> existingTimeDetails = new ArrayList<>();
        if (!reservationSns.isEmpty()) {
            existingTimeDetails = reservationMapper.getReservationTimeDetailsByReservationSns(reservationSns);
        }
        
        // 3. 예약 가능 시간 블록 계산
        List<AvailableTimeBlockDTO> timeBlocks = calculateAvailableTimeBlocks(
            studio, 
            room, 
            date, 
            existingTimeDetails
        );
        
        // 4. 응답 생성
        return new AvailableTimesResponseDTO(
            room.getRoomSn(),
            room.getRoomName(),
            dateStr,
            room.getHourUnitPrice(),
            room.getMinimumReservationHourBlock(),
            new OperatingHoursDTO(
                studio.getStudioBeginningTime().toString(),
                studio.getStudioEndTime().toString()
            ),
            timeBlocks
        );
    }

    /**
     * 예약 등록
     */
    public ReservationResponseDTO createReservation(ReservationRequestDTO requestDTO, Long memberId) {
        // 1. 검증
        StudioRoom room = validateRoom(requestDTO.getRoomSn());
        Studio studio = getStudioByRoomSn(requestDTO.getRoomSn());
        LocalDate reservationDate = parseDate(requestDTO.getReservationDate());
        
        validateReservationRequest(requestDTO, room, studio, reservationDate);
        
        // 2. 예약 생성
        Reservation reservation = new Reservation();
        reservation.setOrderId(generateOrderId());
        reservation.setRoomSn(requestDTO.getRoomSn());
        reservation.setMemberId(memberId);
        reservation.setReservationDate(reservationDate);
        reservation.setReservationStatusCode("PENDING_PAYMENT");
        
        // 총 금액 계산
        int totalHours = calculateTotalHours(requestDTO.getTimeBlocks());
        reservation.setTotalAmount(totalHours * room.getHourUnitPrice());
        
        int count = reservationMapper.insertReservation(reservation);
        if (count > 0) log.info("예약 등록 수: {}", count);
        
        Long reservationSn = reservation.getReservationSn();
        if (reservationSn == null) {
            throw new CustomException(ErrorCode.DATABASE_ERROR);
        }
        
        // 3. 시간 블록 저장
        saveReservationTimeDetails(reservationSn, requestDTO.getReservationDate(), requestDTO.getTimeBlocks());
        
        // 4. 응답 생성
        return convertToReservationResponseDTO(reservationSn, room, studio);
    }

    /**
     * 예약 상세 조회
     */
    public ReservationDetailResponseDTO getReservationDetail(Long reservationSn, Long memberId) {
        // 1. 예약 조회
        Reservation reservation = reservationMapper.getReservationById(reservationSn);
        if (reservation == null) {
            throw new IllegalArgumentException("존재하지 않는 예약입니다.");
        }
        
        // 2. 권한 검증
        StudioRoom room = validateRoom(reservation.getRoomSn());
        Studio studio = getStudioByRoomSn(reservation.getRoomSn());
        
        // 본인 예약이거나 스튜디오 소유자만 조회 가능
        if (!reservation.getMemberId().equals(memberId) && !studio.getMbrId().equals(memberId)) {
            throw new IllegalArgumentException("예약을 조회할 권한이 없습니다.");
        }
        
        // 3. 시간 블록 조회
        List<ReservationTimeDetail> timeDetails = reservationMapper.getReservationTimeDetailsByReservationSn(reservationSn);
        
        // 4. 응답 생성
        return convertToReservationDetailResponseDTO(reservation, room, studio, timeDetails);
    }

    // ============================================
    // 🔧 Private 공통 메서드들
    // ============================================

    /**
     * 방 검증
     */
    private StudioRoom validateRoom(Long roomSn) {
    	StudioRoom room = studioMapper.getRoomById(roomSn);
        if (room == null) {
            throw new IllegalArgumentException("존재하지 않는 방입니다.");
        }
        return room;
    }

    /**
     * 스튜디오 조회 (roomSn으로)
     */
    private Studio getStudioByRoomSn(Long roomSn) {
        StudioRoom room = validateRoom(roomSn);
        Studio studio = studioMapper.getStudioInfoById(room.getStudioSn());
        if (studio == null) {
            throw new IllegalArgumentException("존재하지 않는 스튜디오입니다.");
        }
        return studio;
    }

    /**
     * 날짜 파싱
     */
    private LocalDate parseDate(String dateStr) {
        try {
            return LocalDate.parse(dateStr, DATE_FORMATTER);
        } catch (Exception e) {
            throw new IllegalArgumentException("잘못된 날짜 형식입니다. (yyyy-MM-dd)");
        }
    }

    /**
     * 예약 가능 시간 블록 계산
     */
    private List<AvailableTimeBlockDTO> calculateAvailableTimeBlocks(
            Studio studio, 
            StudioRoom room, 
            LocalDate date,
            List<ReservationTimeDetail> existingTimeDetails) {
        
        List<AvailableTimeBlockDTO> blocks = new ArrayList<>();
        
        LocalTime startTime = studio.getStudioBeginningTime().toLocalTime();
        LocalTime endTime = studio.getStudioEndTime().toLocalTime();
        int blockHours = room.getMinimumReservationHourBlock();
        
        LocalTime currentTime = startTime;
        
        // ✅ 수정: 조건을 명확하게
        while (currentTime.isBefore(endTime)) {
            LocalTime blockEndTime = currentTime.plusHours(blockHours);
            
            // 블록 종료 시간이 운영 종료 시간을 넘으면 중단
            if (blockEndTime.isAfter(endTime)) {
                break;
            }
            
            // 해당 시간대가 예약 가능한지 체크
            boolean isAvailable = isTimeBlockAvailable(
                date, 
                currentTime, 
                blockEndTime, 
                existingTimeDetails
            );
            
            blocks.add(new AvailableTimeBlockDTO(
                currentTime.format(TIME_FORMATTER),
                blockEndTime.format(TIME_FORMATTER),
                isAvailable
            ));
            
            currentTime = blockEndTime;
        }
        
        return blocks;
    }

    /**
     * 시간 블록 예약 가능 여부 체크
     */
    private boolean isTimeBlockAvailable(
            LocalDate date,
            LocalTime blockStart,
            LocalTime blockEnd,
            List<ReservationTimeDetail> existingTimeDetails) {
        
        LocalDateTime blockStartDateTime = LocalDateTime.of(date, blockStart);
        LocalDateTime blockEndDateTime = LocalDateTime.of(date, blockEnd);
        
        for (ReservationTimeDetail detail : existingTimeDetails) {
            // 시간이 겹치는지 확인
            if (isTimeOverlap(
                    blockStartDateTime, 
                    blockEndDateTime,
                    detail.getReservationBeginningTime(),
                    detail.getReservationEndTime())) {
                return false;
            }
        }
        
        return true;
    }

    /**
     * 시간 겹침 여부 확인
     */
    private boolean isTimeOverlap(
            LocalDateTime start1, LocalDateTime end1,
            LocalDateTime start2, LocalDateTime end2) {
        return start1.isBefore(end2) && end1.isAfter(start2);
    }

    /**
     * 예약 요청 검증
     */
    private void validateReservationRequest(
            ReservationRequestDTO requestDTO,
            StudioRoom room,
            Studio studio,
            LocalDate reservationDate) {
        
        // 1. 시간 블록이 있는지 확인
        if (requestDTO.getTimeBlocks() == null || requestDTO.getTimeBlocks().isEmpty()) {
            throw new IllegalArgumentException("예약 시간을 선택해주세요.");
        }
        
        // 2. 중복 예약 체크
        List<Reservation> existingReservations = reservationMapper.getActiveReservationsByRoomAndDate(
            requestDTO.getRoomSn(), 
            reservationDate
        );
        
        if (!existingReservations.isEmpty()) {
            List<Long> reservationSns = existingReservations.stream()
                .map(Reservation::getReservationSn)
                .collect(Collectors.toList());
            
            List<ReservationTimeDetail> existingTimeDetails = 
                reservationMapper.getReservationTimeDetailsByReservationSns(reservationSns);
            
            // 요청한 시간과 기존 예약 시간이 겹치는지 확인
            for (TimeBlockRequestDTO requestBlock : requestDTO.getTimeBlocks()) {
                LocalTime requestStart = LocalTime.parse(requestBlock.getStartTime(), TIME_FORMATTER);
                LocalTime requestEnd = LocalTime.parse(requestBlock.getEndTime(), TIME_FORMATTER);
                
                LocalDateTime requestStartDateTime = LocalDateTime.of(reservationDate, requestStart);
                LocalDateTime requestEndDateTime = LocalDateTime.of(reservationDate, requestEnd);
                
                for (ReservationTimeDetail existingDetail : existingTimeDetails) {
                    if (isTimeOverlap(
                            requestStartDateTime,
                            requestEndDateTime,
                            existingDetail.getReservationBeginningTime(),
                            existingDetail.getReservationEndTime())) {
                        throw new IllegalStateException("이미 예약된 시간대입니다.");
                    }
                }
            }
        }
        
        // 3. 최소 예약 시간 체크
        int totalHours = calculateTotalHours(requestDTO.getTimeBlocks());
        if (totalHours < room.getMinimumReservationHourBlock()) {
            throw new IllegalArgumentException(
                String.format("최소 %d시간 이상 예약해야 합니다.", room.getMinimumReservationHourBlock())
            );
        }
        
        // 4. 운영시간 내 예약인지 확인
        LocalTime studioStart = studio.getStudioBeginningTime().toLocalTime();
        LocalTime studioEnd = studio.getStudioEndTime().toLocalTime();
        
        for (TimeBlockRequestDTO block : requestDTO.getTimeBlocks()) {
            LocalTime blockStart = LocalTime.parse(block.getStartTime(), TIME_FORMATTER);
            LocalTime blockEnd = LocalTime.parse(block.getEndTime(), TIME_FORMATTER);
            
            if (blockStart.isBefore(studioStart) || blockEnd.isAfter(studioEnd)) {
                throw new IllegalArgumentException("운영시간 내에만 예약 가능합니다.");
            }
        }
    }

    /**
     * 총 예약 시간 계산
     */
    private int calculateTotalHours(List<TimeBlockRequestDTO> timeBlocks) {
        int totalMinutes = 0;
        for (TimeBlockRequestDTO block : timeBlocks) {
            LocalTime start = LocalTime.parse(block.getStartTime(), TIME_FORMATTER);
            LocalTime end = LocalTime.parse(block.getEndTime(), TIME_FORMATTER);
            totalMinutes += java.time.Duration.between(start, end).toMinutes();
        }
        return totalMinutes / 60;
    }

    /**
     * 주문 ID 생성
     */
    private String generateOrderId() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyMMddHHmmssSSS");
        return "RSV_" + LocalDateTime.now().format(formatter);
    }

    /**
     * 예약 시간 상세 저장
     */
    private void saveReservationTimeDetails(Long reservationSn, String dateStr, List<TimeBlockRequestDTO> timeBlocks) {
        LocalDate date = LocalDate.parse(dateStr, DATE_FORMATTER);
        
        for (TimeBlockRequestDTO block : timeBlocks) {
            LocalTime startTime = LocalTime.parse(block.getStartTime(), TIME_FORMATTER);
            LocalTime endTime = LocalTime.parse(block.getEndTime(), TIME_FORMATTER);
            
            ReservationTimeDetail detail = new ReservationTimeDetail();
            detail.setReservationSn(reservationSn);
            detail.setReservationBeginningTime(LocalDateTime.of(date, startTime));
            detail.setReservationEndTime(LocalDateTime.of(date, endTime));
            
            int count = reservationMapper.insertReservationTimeDetail(detail);
            if (count > 0) log.info("예약 시간 상세 등록 수: {}", count);
        }
    }

    /**
     * Entity → ReservationResponseDTO 변환
     */
    private ReservationResponseDTO convertToReservationResponseDTO(
            Long reservationSn, 
            StudioRoom room, 
            Studio studio) {
        
        Reservation reservation = reservationMapper.getReservationById(reservationSn);
        List<ReservationTimeDetail> timeDetails = reservationMapper.getReservationTimeDetailsByReservationSn(reservationSn);
        
        List<TimeBlockResponseDTO> timeBlocks = timeDetails.stream()
            .map(detail -> new TimeBlockResponseDTO(
                detail.getReservationBeginningTime().toLocalTime().toString(),
                detail.getReservationEndTime().toLocalTime().toString()
            ))
            .collect(Collectors.toList());
        
        return new ReservationResponseDTO(
            reservation.getReservationSn(),
            reservation.getOrderId(),
            room.getRoomSn(),
            room.getRoomName(),
            studio.getStudioName(),
            reservation.getReservationDate().toString(),
            reservation.getTotalAmount(),
            reservation.getReservationStatusCode(),
            timeBlocks,
            reservation.getCreatedDateTime().format(DATETIME_FORMATTER)
        );
    }

    /**
     * Entity → ReservationDetailResponseDTO 변환
     */
    private ReservationDetailResponseDTO convertToReservationDetailResponseDTO(
            Reservation reservation,
            StudioRoom room,
            Studio studio,
            List<ReservationTimeDetail> timeDetails) {
        
        List<TimeBlockResponseDTO> timeBlocks = timeDetails.stream()
            .map(detail -> new TimeBlockResponseDTO(
                detail.getReservationBeginningTime().toLocalTime().toString(),
                detail.getReservationEndTime().toLocalTime().toString()
            ))
            .collect(Collectors.toList());
        
        // TODO: 회원 정보 조회 로직 추가 필요 (MemberMapper)
        // 현재는 임시로 memberId만 사용
        BookerInfoDTO booker = new BookerInfoDTO(
            reservation.getMemberId(),
            "임시 닉네임",  // TODO: 실제 회원 정보에서 가져오기
            "temp@example.com"  // TODO: 실제 회원 정보에서 가져오기
        );
        
        RoomInfoDTO roomInfo = new RoomInfoDTO(
            room.getRoomSn(),
            room.getRoomName(),
            studio.getStudioSn(),
            studio.getStudioName()
        );
        
        return new ReservationDetailResponseDTO(
            reservation.getReservationSn(),
            reservation.getOrderId(),
            roomInfo,
            reservation.getReservationDate().toString(),
            reservation.getTotalAmount(),
            reservation.getReservationStatusCode(),
            timeBlocks,
            booker,
            reservation.getCreatedDateTime().format(DATETIME_FORMATTER)
        );
    }
}