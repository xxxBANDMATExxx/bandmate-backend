package com.bandmate.trade.controller;

import java.util.List;

import org.springframework.http.HttpRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.bandmate.common.response.ApiResponse;
import com.bandmate.file.entity.ComtnFile;
import com.bandmate.file.service.FileService;
import com.bandmate.file.util.FilesUtils;
import com.bandmate.security.model.CustomUserDetails;
import com.bandmate.security.service.CustomUserDetailsService;
import com.bandmate.trade.dto.InstrumentHierarchyDTO;
import com.bandmate.trade.dto.TradePostDTO;
import com.bandmate.trade.dto.TradeRequestDTO;
import com.bandmate.trade.dto.TradeResponseDTO;
import com.bandmate.trade.service.TradeService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api")
public class TradeController {

    private final CustomUserDetailsService customUserDetailsService;

	private final TradeService tradeService;
	private final FileService fileService;
	private final FilesUtils filesUtils;
	
	// 중고악기 게시글 조회
	@GetMapping("/trade")
	public ResponseEntity<ApiResponse<List<TradePostDTO>>> getTradePost(
			@AuthenticationPrincipal CustomUserDetails userDetails,
			HttpServletRequest request) {
		
		
		Long mbrId = null;
		if(userDetails != null) {
			mbrId = userDetails.getMemberInfo().getMemberId();
		}
				
		List<TradePostDTO> trades = tradeService.getTrades(mbrId); 
		
		return ResponseEntity.ok(ApiResponse.success(trades, request.getRequestURI()));
	}
	
	// 중고악기 상세 게시글 조회
	@GetMapping("/trade/post/{tradeNO}")
	public ResponseEntity<ApiResponse<TradeResponseDTO>> getTrade(
			@PathVariable(name="tradeNO") Long tradePostNO,
			@AuthenticationPrincipal CustomUserDetails userDetails,
			HttpServletRequest request){
		Long mbrId = (userDetails != null ) ? userDetails.getMemberInfo().getMemberId() : null ;
		TradeResponseDTO responseDTO = tradeService.getTradebyId(tradePostNO, mbrId);
		
		return ResponseEntity.ok(ApiResponse.success(responseDTO, request.getRequestURI()));
	}
	// 게시글 작성,수정시 악기 대분류,중분류 조회 api
	@PostMapping("/instequipment")
	public ResponseEntity<?> getInstEquipmentId(
			@RequestBody(required = false) List<String> instequipList
		   ,HttpServletRequest request){
		
		List<InstrumentHierarchyDTO> instClassify = tradeService.getInstClassify(instequipList);		
//		log.info("{}<!<!<<!<!<!<!<!<!",instClassify);
		return ResponseEntity
					.ok()
					.body(ApiResponse.success(instClassify, request.getRequestURI()));
	}

	// 중고악기 게시글 작성
	@PostMapping(value = "/trade/post", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> createTradePost(
			@ModelAttribute TradeRequestDTO requestDTO,
			@RequestPart(name = "files" , required = false ) List<MultipartFile> images,
			@AuthenticationPrincipal CustomUserDetails userDetails,
			HttpServletRequest request) {
		
		Long mbrId = userDetails.getMemberInfo().getMemberId();
		String memberEmail = userDetails.getMemberInfo().getMemberEmail();
		
		requestDTO.setMemberEmail(memberEmail);
		requestDTO.setImages(images);
		
		var uploadFileList = filesUtils.uploadFiles(images);
		
		TradeResponseDTO responseDTO = tradeService.writeTradePost(requestDTO,mbrId,uploadFileList);
		
		log.info("uploadFileList: {}", uploadFileList);
		
		return ResponseEntity.status(201)
							 .body(ApiResponse.created("완료후 데이터" , request.getRequestURI()));		
	}
	
	// 리액트 퀼 이용한 에디터 이미지 임시저장
	@PostMapping(value = "/trade/post/temp-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> uploadEditor(	@RequestPart("file") MultipartFile multipartFile,
											@AuthenticationPrincipal CustomUserDetails userDetails,
											HttpServletRequest request  ){
		String memberEmail = userDetails.getMemberInfo().getMemberEmail();
		log.info("{}<<<<<<<<<<<<<", multipartFile.getOriginalFilename());
		// var uploadFileInfo = filesUtils.uploadFile(multipartFile);
		ComtnFile uploadFileInfo = tradeService.uploadTempEditorImage(multipartFile, memberEmail);
		log.info("uploadFileInfo: {}<<<<<<<<<<<<<21332132132312", uploadFileInfo);
		
		return ResponseEntity.status(201)
				 .body(ApiResponse.created(uploadFileInfo , request.getRequestURI()));
	}
	
	// 중고악기 게시글 삭제
	@DeleteMapping("/trade/{tradeNO}")
	public ResponseEntity<ApiResponse<TradeResponseDTO>> deleteTradePost(
			@PathVariable(name = "tradeNO") Long tradeNO,
			@AuthenticationPrincipal CustomUserDetails userDetails,
			HttpServletRequest request){
		
		Long mbrId = userDetails.getMemberInfo().getMemberId();
		TradeResponseDTO responseDTO = tradeService.deletePost(mbrId,tradeNO);
		
	return ResponseEntity.ok(ApiResponse.success( null , request.getRequestURI()));	
	}
	
	// 중고악기 게시글 수정
	@PutMapping(value = "/trade/edit/{tradeNO}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ApiResponse<TradeResponseDTO>> editTradePost(
			@PathVariable Long tradeNO,
			@ModelAttribute TradeRequestDTO requestDTO,
			@RequestPart(name = "files" , required = false ) List<MultipartFile> images,
			@AuthenticationPrincipal CustomUserDetails userDetails,
			HttpServletRequest request){
		
		Long mbrId = userDetails.getMemberInfo().getMemberId();
		String memberEmail = userDetails.getMemberInfo().getMemberEmail();
		
		List<ComtnFile> uploadFileList = null;
		if(images != null && !images.isEmpty()) {
			uploadFileList = filesUtils.uploadFiles(images);
		}
		
		requestDTO.setMemberEmail(memberEmail);
		
		TradeResponseDTO responseDTO = tradeService.EditTrade(requestDTO,tradeNO,mbrId,uploadFileList);
		
		return ResponseEntity.status(201)
							 .body(ApiResponse.success(responseDTO, request.getRequestURI()));
	} 
}
