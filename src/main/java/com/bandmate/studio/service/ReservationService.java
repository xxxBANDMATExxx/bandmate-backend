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
import com.bandmate.member.mapper.MemberMapper;
import com.bandmate.studio.dto.AvailableTimeBlockDTO;
import com.bandmate.studio.dto.AvailableTimesResponseDTO;
import com.bandmate.studio.dto.BookerInfoDTO;
import com.bandmate.studio.dto.CancelReservationResponseDTO;
import com.bandmate.studio.dto.MyReservationResponseDTO;
import com.bandmate.studio.dto.OperatingHoursDTO;
import com.bandmate.studio.dto.ReservationDetailResponseDTO;
import com.bandmate.studio.dto.ReservationRequestDTO;
import com.bandmate.studio.dto.ReservationResponseDTO;
import com.bandmate.studio.dto.RoomInfoDTO;
import com.bandmate.studio.dto.StatisticsResponseDTO;
import com.bandmate.studio.dto.StudioReservationListResponseDTO;
import com.bandmate.studio.dto.StudioReservationResponseDTO;
import com.bandmate.studio.dto.TimeBlockRequestDTO;
import com.bandmate.studio.dto.TimeBlockResponseDTO;
import com.bandmate.studio.dto.TodayReservationListResponseDTO;
import com.bandmate.studio.dto.TodayReservationResponseDTO;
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
    private final MemberMapper memberMapper;
    
    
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
        List<Reservation> existingReservations = reservationMapper.getActiveReservationsByRoomSnAndDate(roomSn, date);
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
        reservation.setReservationStatusCode("rsvt_stts_01");  // ✅ 변경: 예약확정
        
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
    public ReservationDetailResponseDTO getReservationDetail(
            Long reservationSn, 
            Long memberId,
            String currentUserNickname,
            String currentUserEmail) {
        
        // 1. 예약 조회
        Reservation reservation = reservationMapper.getReservationById(reservationSn);
        if (reservation == null) {
            throw new IllegalArgumentException("존재하지 않는 예약입니다.");
        }
        
        // 2. 권한 검증
        StudioRoom room = validateRoom(reservation.getRoomSn());
        Studio studio = getStudioByRoomSn(reservation.getRoomSn());
        
        if (!reservation.getMemberId().equals(memberId) && !studio.getMbrId().equals(memberId)) {
            throw new IllegalArgumentException("예약을 조회할 권한이 없습니다.");
        }
        
        // 3. 시간 블록 조회
        List<ReservationTimeDetail> timeDetails = reservationMapper.getReservationTimeDetailsByReservationSn(reservationSn);
        
        // 4. 응답 생성
        return convertToReservationDetailResponseDTO(
            reservation, 
            room, 
            studio, 
            timeDetails, 
            memberId,
            currentUserNickname,
            currentUserEmail
        );
    }

    // ============================================
    // 🔧 Private 공통 메서드들
    // ============================================

    /**
     * 방 검증
     */
    private StudioRoom validateRoom(Long roomSn) {
    	StudioRoom room = studioMapper.getStudioRoomInfoById(roomSn);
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
        List<Reservation> existingReservations = reservationMapper.getActiveReservationsByRoomSnAndDate(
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
            List<ReservationTimeDetail> timeDetails,
            Long currentMemberId,
            String currentUserNickname,
            String currentUserEmail) {
        
        List<TimeBlockResponseDTO> timeBlocks = timeDetails.stream()
            .map(detail -> new TimeBlockResponseDTO(
                detail.getReservationBeginningTime().toLocalTime().toString(),
                detail.getReservationEndTime().toLocalTime().toString()
            ))
            .collect(Collectors.toList());
        
        // 예약자 정보
        BookerInfoDTO booker;
        if (reservation.getMemberId().equals(currentMemberId)) {
            // ✅ 본인 예약: JWT에서 가져온 정보 사용
            booker = new BookerInfoDTO(
                reservation.getMemberId(),
                currentUserNickname,  // ✅ 변수 사용!
                currentUserEmail       // ✅ 변수 사용!
            );
        } else {
            // ✅ 스튜디오 소유자가 다른 사람 예약 조회: DB에서 조회
            booker = getMemberInfo(reservation.getMemberId());
        }
        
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
    
    
    /**
     * 회원 정보 조회 (DB에서)
     */
    private BookerInfoDTO getMemberInfo(Long memberId) {
        // TODO: MemberMapper 추가 후 구현
        // Member member = memberMapper.getMemberById(memberId);
        // return new BookerInfoDTO(member.getMemberId(), member.getNickname(), member.getEmail());
        
        // 임시
        return new BookerInfoDTO(memberId, "조회필요", "조회필요");
    }    
    
    
    /**
     * 내 예약 목록 조회 (구매자)
     */
    public List<MyReservationResponseDTO> getMyReservations(
            Long memberId, 
            String status, 
            String startDate, 
            String endDate) {
        
        // 1. 기본값 설정
        if (startDate == null || startDate.isEmpty()) {
            startDate = LocalDate.now().minusYears(1).toString();
        }
        if (endDate == null || endDate.isEmpty()) {
            endDate = LocalDate.now().toString();
        }
        
        // 2. 상태 코드 변환
        String statusCode = convertStatusToCode(status);
        
        // 3. 예약 목록 조회
        List<Reservation> reservations = reservationMapper.getMyReservations(
            memberId, statusCode, startDate, endDate
        );
        
        // 4. DTO 변환
        return reservations.stream()
            .map(this::convertToMyReservationDTO)
            .collect(Collectors.toList());
    }

    /**
     * 스튜디오별 예약 목록 조회 (판매자)
     */
    public StudioReservationListResponseDTO getStudioReservations(
            Long studioSn,
            Long memberId,
            String status,
            String date,
            Long roomSn) {
        
        // 1. 권한 검증: 스튜디오 소유자만 조회 가능
        Studio studio = studioMapper.getStudioInfoById(studioSn);
        if (studio == null) {
            throw new IllegalArgumentException("존재하지 않는 스튜디오입니다.");
        }
        if (!studio.getMbrId().equals(memberId)) {
            throw new IllegalArgumentException("본인의 스튜디오만 조회할 수 있습니다.");
        }
        
        // 2. 상태 코드 변환
        String statusCode = convertStatusToCode(status);
        
        // 3. 예약 목록 조회
        List<Reservation> reservations = reservationMapper.getStudioReservations(
            studioSn, statusCode, date, roomSn
        );
        
        // 4. DTO 변환
        List<StudioReservationResponseDTO> reservationDTOs = reservations.stream()
            .map(this::convertToStudioReservationDTO)
            .collect(Collectors.toList());
        
        return new StudioReservationListResponseDTO(
            studio.getStudioSn(),
            studio.getStudioName(),
            reservationDTOs
        );
    }

    /**
     * 예약 취소
     */
    public CancelReservationResponseDTO cancelReservation(Long reservationSn, Long memberId, String cancelReason) {
        // 1. 예약 조회 및 권한 검증
        Reservation reservation = validateReservationForCancel(reservationSn, memberId);
        
        // 2. 취소 가능 조건 검증
        validateCancelConditions(reservation);
        
        // 3. 취소자 구분 (예약자 vs 스튜디오 소유자)
        String canceledBy = determineCanceledBy(reservation, memberId);
        
        // 4. 취소 처리
        processCancellation(reservation, memberId, cancelReason);
        
        // 5. 응답 생성
        return new CancelReservationResponseDTO(
            reservation.getReservationSn(),
            canceledBy,
            LocalDateTime.now().format(DATETIME_FORMATTER),
            cancelReason,
            "예약이 취소되었습니다."
        );
    }

    /**
     * 오늘의 예약 현황 (판매자)
     */
    public TodayReservationListResponseDTO getTodayReservations(Long studioSn, Long memberId) {
        // 1. 권한 검증
        Studio studio = validateStudioOwner(studioSn, memberId);
        
        // 2. 오늘의 예약 조회
        List<Reservation> reservations = reservationMapper.getTodayReservations(studioSn);
        
        // 3. DTO 변환
        List<TodayReservationResponseDTO> todayReservations = reservations.stream()
            .map(this::convertToTodayReservationDTO)
            .collect(Collectors.toList());
        
        return new TodayReservationListResponseDTO(
            studio.getStudioSn(),
            studio.getStudioName(),
            LocalDate.now().toString(),
            todayReservations
        );
    }

    /**
     * 스튜디오 통계 (판매자)
     */
    public StatisticsResponseDTO getStudioStatistics(Long studioSn, Long memberId) {
        // 1. 권한 검증
        Studio studio = validateStudioOwner(studioSn, memberId);
        
        // 2. 통계 조회
        Integer todayCount = reservationMapper.countTodayReservations(studioSn);
        Integer monthlyCount = reservationMapper.countMonthlyReservations(studioSn);
        Integer monthlyRevenue = reservationMapper.sumMonthlyRevenue(studioSn);
        
        // 3. null 처리
        if (todayCount == null) todayCount = 0;
        if (monthlyCount == null) monthlyCount = 0;
        if (monthlyRevenue == null) monthlyRevenue = 0;
        
        return new StatisticsResponseDTO(
            studio.getStudioSn(),
            studio.getStudioName(),
            todayCount,
            monthlyCount,
            monthlyRevenue
        );
    }

    // ============================================
    // 🔧 Phase 2 Private 공통 메서드들
    // ============================================

    /**
     * 상태 문자열 → 상태 코드 변환
     */
    private String convertStatusToCode(String status) {
        if (status == null || status.equals("전체")) {
            return null;  // 전체 조회
        }
        
        return switch (status) {
            case "예약완료" -> "rsvt_stts_01";
            case "예약취소" -> "rsvt_stts_02";
            case "이용완료" -> "rsvt_stts_03";
            default -> null;
        };
    }

    /**
     * 상태 코드 → 상태 문자열 변환
     */
    private String convertCodeToStatus(String statusCode) {
        return switch (statusCode) {
            case "rsvt_stts_01" -> "예약완료";
            case "rsvt_stts_02" -> "예약취소";
            case "rsvt_stts_03" -> "이용완료";
            default -> "알 수 없음";
        };
    }

    /**
     * 시간 블록 문자열 조합
     */
    private String combineTimeBlocks(List<ReservationTimeDetail> timeDetails) {
        if (timeDetails == null || timeDetails.isEmpty()) {
            return "";
        }
        
        return timeDetails.stream()
            .map(detail -> {
                String start = detail.getReservationBeginningTime().toLocalTime().format(TIME_FORMATTER);
                String end = detail.getReservationEndTime().toLocalTime().format(TIME_FORMATTER);
                return start + "-" + end;
            })
            .collect(Collectors.joining(", "));
    }

    /**
     * 시간 슬롯 조합 (연속된 시간은 시작-끝만)
     */
    private String combineTimeSlot(List<ReservationTimeDetail> timeDetails) {
        if (timeDetails == null || timeDetails.isEmpty()) {
            return "";
        }
        
        // 시작 시간과 끝 시간만 표시
        LocalTime firstStart = timeDetails.get(0).getReservationBeginningTime().toLocalTime();
        LocalTime lastEnd = timeDetails.get(timeDetails.size() - 1).getReservationEndTime().toLocalTime();
        
        return firstStart.format(TIME_FORMATTER) + " - " + lastEnd.format(TIME_FORMATTER);
    }

    /**
     * Entity → MyReservationResponseDTO 변환
     */
    private MyReservationResponseDTO convertToMyReservationDTO(Reservation reservation) {
        // 방 정보 조회
    	StudioRoom room = validateRoom(reservation.getRoomSn());
        Studio studio = studioMapper.getStudioInfoById(room.getStudioSn());
        
        // 시간 블록 조회 및 조합
        List<ReservationTimeDetail> timeDetails = 
            reservationMapper.getReservationTimeDetailsByReservationSn(reservation.getReservationSn());
        String timeBlocks = combineTimeBlocks(timeDetails);
        
        return new MyReservationResponseDTO(
            reservation.getReservationSn(),
            reservation.getOrderId(),
            reservation.getReservationDate().toString(),
            studio.getStudioName(),
            room.getRoomName(),
            timeBlocks,
            reservation.getTotalAmount(),
            convertCodeToStatus(reservation.getReservationStatusCode()),
            reservation.getCreatedDateTime().format(DATETIME_FORMATTER)
        );
    }

    /**
     * Entity → StudioReservationResponseDTO 변환
     */
    private StudioReservationResponseDTO convertToStudioReservationDTO(Reservation reservation) {
        // 방 정보 조회
    	StudioRoom room = validateRoom(reservation.getRoomSn());
        
        // 시간 블록 조회 및 조합
        List<ReservationTimeDetail> timeDetails = 
            reservationMapper.getReservationTimeDetailsByReservationSn(reservation.getReservationSn());
        String timeBlocks = combineTimeBlocks(timeDetails);
        
        // 예약자 정보 조회
        BookerInfoDTO booker = getMemberInfo(reservation.getMemberId());
        
        return new StudioReservationResponseDTO(
            reservation.getReservationSn(),
            reservation.getOrderId(),
            reservation.getReservationDate().toString(),
            room.getRoomName(),
            timeBlocks,
            booker.nickname(),
            "010-****-****",  // TODO: 전화번호 마스킹 처리
            reservation.getTotalAmount(),
            convertCodeToStatus(reservation.getReservationStatusCode()),
            reservation.getCreatedDateTime().format(DATETIME_FORMATTER)
        );
    }

    /**
     * Entity → TodayReservationResponseDTO 변환
     */
    private TodayReservationResponseDTO convertToTodayReservationDTO(Reservation reservation) {
        // 방 정보 조회
    	StudioRoom room = validateRoom(reservation.getRoomSn());
        Studio studio = studioMapper.getStudioInfoById(room.getStudioSn());
        
        // 시간 블록 조회 및 조합
        List<ReservationTimeDetail> timeDetails = 
            reservationMapper.getReservationTimeDetailsByReservationSn(reservation.getReservationSn());
        String timeSlot = combineTimeSlot(timeDetails);
        
        // 예약자 정보 조회
        BookerInfoDTO booker = getMemberInfo(reservation.getMemberId());
        
        return new TodayReservationResponseDTO(
            reservation.getReservationSn(),
            studio.getStudioName() + " - " + room.getRoomName(),
            timeSlot,
            booker.nickname(),
            convertCodeToStatus(reservation.getReservationStatusCode())
        );
    }

    /**
     * 취소 가능한 예약인지 검증 및 조회
     */
    private Reservation validateReservationForCancel(Long reservationSn, Long memberId) {
        // 예약 조회
        Reservation reservation = reservationMapper.getReservationById(reservationSn);
        if (reservation == null) {
            throw new IllegalArgumentException("존재하지 않는 예약입니다.");
        }
        
        // 권한 검증: 예약자 본인 또는 스튜디오 소유자
        StudioRoom room = validateRoom(reservation.getRoomSn());
        Studio studio = studioMapper.getStudioInfoById(room.getStudioSn());
        
        boolean isBooker = reservation.getMemberId().equals(memberId);
        boolean isStudioOwner = studio.getMbrId().equals(memberId);
        
        if (!isBooker && !isStudioOwner) {
            throw new IllegalArgumentException("예약을 취소할 권한이 없습니다.");
        }
        
        return reservation;
    }

    /**
     * 취소 가능 조건 검증
     */
    private void validateCancelConditions(Reservation reservation) {
        // 1. 상태 확인
        if ("rsvt_stts_02".equals(reservation.getReservationStatusCode())) {
            throw new IllegalStateException("이미 취소된 예약입니다.");
        }
        
        if ("rsvt_stts_03".equals(reservation.getReservationStatusCode())) {
            throw new IllegalStateException("이용 완료된 예약은 취소할 수 없습니다.");
        }
        
        // 2. 날짜 확인 (예약 당일 또는 지난 날짜는 취소 불가)
        LocalDate today = LocalDate.now();
        if (reservation.getReservationDate().isBefore(today) || 
            reservation.getReservationDate().equals(today)) {
            throw new IllegalStateException("예약 당일 또는 지난 예약은 취소할 수 없습니다.");
        }
    }

    /**
     * 취소자 구분 (예약자 vs 스튜디오 소유자)
     */
    private String determineCanceledBy(Reservation reservation, Long memberId) {
        if (reservation.getMemberId().equals(memberId)) {
            return "BUYER";
        } else {
            return "SELLER";
        }
    }

    /**
     * 취소 처리
     */
    private void processCancellation(Reservation reservation, Long memberId, String cancelReason) {
        reservation.setReservationStatusCode("rsvt_stts_02");  // 예약취소
        reservation.setCancelMemberId(memberId);
        reservation.setCancelDateTime(LocalDateTime.now());
        reservation.setCancelReason(cancelReason);
        
        int count = reservationMapper.updateReservation(reservation);
        if (count > 0) {
            log.info("예약 취소 완료: reservationSn={}", reservation.getReservationSn());
        }
    }

    /**
     * 스튜디오 소유자 검증
     */
    private Studio validateStudioOwner(Long studioSn, Long memberId) {
        Studio studio = studioMapper.getStudioInfoById(studioSn);
        if (studio == null) {
            throw new IllegalArgumentException("존재하지 않는 스튜디오입니다.");
        }
        
        if (!studio.getMbrId().equals(memberId)) {
            throw new IllegalArgumentException("본인의 스튜디오만 조회할 수 있습니다.");
        }
        
        return studio;
    }
    
}