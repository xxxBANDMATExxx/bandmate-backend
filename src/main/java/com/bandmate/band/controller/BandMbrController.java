package com.bandmate.band.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.bandmate.band.entity.BandMember;
import com.bandmate.band.service.BandMbrService;

@RestController
@RequestMapping("/api/band/member")
public class BandMbrController {

    private final BandMbrService bandMbrService;

    public BandMbrController(BandMbrService bandMbrService) {
        this.bandMbrService = bandMbrService;
    }

    // 1. 밴드 회원 등록
    @PostMapping("/create")
    public void createBandMember(@RequestBody BandMember bandMember) {
        bandMbrService.createBandMember(bandMember);
    }

    // 2. 특정 밴드 회원 목록 조회
    @GetMapping("/{bandId}")
    public List<BandMember> getBandMembers(@PathVariable Long bandId) {
        return bandMbrService.getBandMembers(bandId);
    }

    // 3. 가입 상태 변경
    @PutMapping("/status")
    public void changeBandMemberStatus(@RequestBody BandMember bandMember) {
        bandMbrService.changeBandMemberStatus(bandMember);
    }
}
