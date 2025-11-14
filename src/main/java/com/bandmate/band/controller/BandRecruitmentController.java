package com.bandmate.band.controller;

import com.bandmate.band.dto.BandRecruitmentRequestDTO;
import com.bandmate.band.dto.BandRecruitmentResponseDTO;
import com.bandmate.band.service.BandRecruitmentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/band/recruitment")
public class BandRecruitmentController {

    private final BandRecruitmentService service;

    public BandRecruitmentController(BandRecruitmentService service) {
        this.service = service;
    }

    // 등록
    @PostMapping
    public BandRecruitmentResponseDTO create(@RequestBody BandRecruitmentRequestDTO dto) {
        return service.create(dto);
    }

    // 전체 조회
    @GetMapping
    public List<BandRecruitmentResponseDTO> getAll() {
        return service.getAll();
    }

    // 상세 조회
    @GetMapping("/{id}")
    public BandRecruitmentResponseDTO getById(@PathVariable Long id) {
        return service.getById(id);
    }

    // 수정
    @PutMapping
    public void update(@RequestBody BandRecruitmentRequestDTO dto) {
        service.update(dto);
    }

    // 삭제
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
