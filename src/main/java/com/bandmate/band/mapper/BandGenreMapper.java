package com.bandmate.band.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import com.bandmate.band.dto.BandGenreRequestDTO;
import com.bandmate.band.dto.BandGenreResponseDTO;

@Mapper
public interface BandGenreMapper {

    // 1️⃣ 밴드에 장르 추가 (RequestDTO 사용)
    void insertBandGenre(BandGenreRequestDTO bandGenre);

    // 2️⃣ 밴드별 장르 조회 (ResponseDTO 사용)
    List<BandGenreResponseDTO> selectByBandId(Long bandId);

    // 3️⃣ 밴드별 장르 삭제 (밴드 ID로 삭제)
    void deleteByBandId(Long bandId);
}
