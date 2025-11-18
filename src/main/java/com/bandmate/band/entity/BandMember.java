package com.bandmate.band.entity;

import java.time.LocalDate;

// 데이터를 저장하는 상자 만들기!
public class BandMember {

    // 밴드-회원 고유 번호 (1번, 2번, 3번 이런 느낌)
    private Long bandMbrSn;

    // 어떤 밴드인지 (밴드 ID)
    private Long bandId;

    // 어떤 회원인지 (회원 ID)
    private Long mbrId;

    // 밴드에서 무슨 역할인지 (예: 리더, 멤버)
    private String bandJbttlCd;

    // 지금 상태 (신청 / 확정 / 탈퇴)
    private String joinSttsCd;

    // 언제 들어왔는지?
    private LocalDate joinYmd;

    // 언제 나갔는지?
    private LocalDate whdwlYmd;

    // 아래는 그냥 getter/setter라고 하는 문들 (자동문처럼 생각하면 돼!)
    public Long getBandMbrSn() { return bandMbrSn; }
    public void setBandMbrSn(Long bandMbrSn) { this.bandMbrSn = bandMbrSn; }

    public Long getBandId() { return bandId; }
    public void setBandId(Long bandId) { this.bandId = bandId; }

    public Long getMbrId() { return mbrId; }
    public void setMbrId(Long mbrId) { this.mbrId = mbrId; }

    public String getBandJbttlCd() { return bandJbttlCd; }
    public void setBandJbttlCd(String bandJbttlCd) { this.bandJbttlCd = bandJbttlCd; }

    public String getJoinSttsCd() { return joinSttsCd; }
    public void setJoinSttsCd(String joinSttsCd) { this.joinSttsCd = joinSttsCd; }

    public LocalDate getJoinYmd() { return joinYmd; }
    public void setJoinYmd(LocalDate joinYmd) { this.joinYmd = joinYmd; }

    public LocalDate getWhdwlYmd() { return whdwlYmd; }
    public void setWhdwlYmd(LocalDate whdwlYmd) { this.whdwlYmd = whdwlYmd; }
}
