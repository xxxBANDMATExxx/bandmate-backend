package com.bandmate.band.service;

import com.bandmate.band.dto.BandRecruitmentRequestDTO;
import com.bandmate.band.dto.BandRecruitmentResponseDTO;
import com.bandmate.band.entity.BandRecruitment;
import com.bandmate.band.mapper.BandRecruitmentMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BandRecruitmentService {

    private final BandRecruitmentMapper mapper;

    public BandRecruitmentService(BandRecruitmentMapper mapper) {
        this.mapper = mapper;
    }

    // 등록
    public BandRecruitmentResponseDTO create(BandRecruitmentRequestDTO dto) {
        BandRecruitment entity = new BandRecruitment();
        entity.setBandId(dto.getBandId());
        entity.setPrfBgngAgeCd(dto.getPrfBgngAgeCd());
        entity.setPrfEndAgeCd(dto.getPrfEndAgeCd());
        entity.setAreaCd(dto.getAreaCd());
        entity.setPostNo(dto.getPostNo());
        entity.setUseYn(dto.getUseYn());

        mapper.insertBandRecruitment(entity);

        BandRecruitmentResponseDTO response = new BandRecruitmentResponseDTO();
        response.setBandRcrmtPostNo(entity.getBandRcrmtPostNo());
        response.setBandId(entity.getBandId());
        response.setPrfBgngAgeCd(entity.getPrfBgngAgeCd());
        response.setPrfEndAgeCd(entity.getPrfEndAgeCd());
        response.setAreaCd(entity.getAreaCd());
        response.setPostNo(entity.getPostNo());
        response.setUseYn(entity.getUseYn());

        return response;
    }

    // 전체 조회
    public List<BandRecruitmentResponseDTO> getAll() {
        List<BandRecruitment> entities = mapper.selectAll();
        
        if (entities == null) {
            entities = new ArrayList<>();
        }

        return entities.stream()
                .filter(entity -> entity != null) // null 제거
                .map(entity -> {
                    BandRecruitmentResponseDTO dto = new BandRecruitmentResponseDTO();
                    dto.setBandRcrmtPostNo(entity.getBandRcrmtPostNo());
                    dto.setBandId(entity.getBandId());
                    dto.setPrfBgngAgeCd(entity.getPrfBgngAgeCd());
                    dto.setPrfEndAgeCd(entity.getPrfEndAgeCd());
                    dto.setAreaCd(entity.getAreaCd());
                    dto.setPostNo(entity.getPostNo());
                    dto.setUseYn(entity.getUseYn());
                    return dto;
                }).collect(Collectors.toList());
    }

    // 상세 조회
    public BandRecruitmentResponseDTO getById(Long id) {
        BandRecruitment entity = mapper.selectById(id);

        if (entity == null) {
            // null이면 빈 DTO 반환하거나 예외 던질 수도 있음
            return new BandRecruitmentResponseDTO();
        }

        BandRecruitmentResponseDTO dto = new BandRecruitmentResponseDTO();
        dto.setBandRcrmtPostNo(entity.getBandRcrmtPostNo());
        dto.setBandId(entity.getBandId());
        dto.setPrfBgngAgeCd(entity.getPrfBgngAgeCd());
        dto.setPrfEndAgeCd(entity.getPrfEndAgeCd());
        dto.setAreaCd(entity.getAreaCd());
        dto.setPostNo(entity.getPostNo());
        dto.setUseYn(entity.getUseYn());
        return dto;
    }

    // 수정
    public void update(BandRecruitmentRequestDTO dto) {
        if (dto.getBandRcrmtPostNo() == null) {
            throw new IllegalArgumentException("수정할 글의 PK가 필요합니다.");
        }

        BandRecruitment entity = new BandRecruitment();
        entity.setBandRcrmtPostNo(dto.getBandRcrmtPostNo());
        entity.setBandId(dto.getBandId());
        entity.setPrfBgngAgeCd(dto.getPrfBgngAgeCd());
        entity.setPrfEndAgeCd(dto.getPrfEndAgeCd());
        entity.setAreaCd(dto.getAreaCd());
        entity.setPostNo(dto.getPostNo()); 
        entity.setUseYn(dto.getUseYn());

        mapper.updateBandRecruitment(entity);
    }

    // 삭제
    public void delete(Long id) {
        mapper.deleteBandRecruitment(id);
    }
}
