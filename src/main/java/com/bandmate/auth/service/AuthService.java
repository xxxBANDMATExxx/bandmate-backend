package com.bandmate.auth.service;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bandmate.auth.dto.Account;
import com.bandmate.auth.dto.RefreshTokenInfo;
import com.bandmate.auth.dto.ReissueRequest;
import com.bandmate.auth.dto.ReissueResponse;
import com.bandmate.auth.dto.RequestResetPassword;
import com.bandmate.auth.dto.ResetPassword;
import com.bandmate.auth.entity.Password;
import com.bandmate.auth.mapper.AuthMapper;
import com.bandmate.common.email.EmailService;
import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;
import com.bandmate.member.dto.Role;
import com.bandmate.member.entity.Member;
import com.bandmate.member.mapper.MemberMapper;
import com.bandmate.security.utils.JwtProvider;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class AuthService {
	@Qualifier("passwordEncoder")
	private final PasswordEncoder passwordEncoder;
	private final MemberMapper memberMapper;
	private final AuthMapper authMapper;
	private final JwtProvider jwtProvider;
	private final EmailService emailService;
	
	public Account join(Account account) {
		
		String password = account.getMemberPassword();
		String nickName = account.getMemberNickname();
//		
//		int existingAccount = memberMapper.findMemberNickname(nickName);
//		
//		if(existingAccount > 0) {
//			throw new CustomException(ErrorCode.DUPLICATE_NICKNAME);
//		}
//	
				
		var saveAccount = Account.builder()
								 .memberEmail(account.getMemberEmail())
								 .memberPassword(passwordEncoder.encode(password))
								 .memberNickname(account.getMemberNickname())
								 .memberBirthDate(account.getMemberBirthDate())
								 .build();
		memberMapper.saveAccount(saveAccount);
		
		return saveAccount; 
	}
	public void logout(String accessToken) {
		if(!jwtProvider.validateToken(accessToken)) {
			throw new CustomException(ErrorCode.INVALID_TOKEN);
		}
		
		if(authMapper.existsInBlackList(accessToken)) {
			return;
		}
		
		String email = jwtProvider.getMemberEmailFromToken(accessToken);
		
		Member member = memberMapper.findByEmail(email)
									.orElseThrow(() -> new CustomException(ErrorCode.NOT_FOUND)); 
		
		Long memberId = member.getMemberId();
		
		
		Date expirationDate = jwtProvider.getExpirationDate(accessToken);
		
		SimpleDateFormat datetimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

		authMapper.insertBlacklist(accessToken, datetimeFormat.format(expirationDate), memberId);
	}
	
	
	public void saveRefreshToken(String tokenValue , Long memberId, String expirationTime) {
		
		authMapper.saveRefreshToken(tokenValue, memberId, expirationTime);
	}
	
	public ReissueResponse reissue(ReissueRequest reissueRequest) {
			String oldRefreshToken = reissueRequest.getRefreshToken();
			
			if(!jwtProvider.validateToken(oldRefreshToken)) {
				throw new CustomException(ErrorCode.INVALID_TOKEN);
			}
			
			System.out.println(">>> "+oldRefreshToken);
			
			RefreshTokenInfo refreshTokenInfo = authMapper.findRefreshToken(oldRefreshToken)
														  .orElseThrow(()-> new CustomException(ErrorCode.TOKEN_NOT_FOUND));
			
			authMapper.deleteRefreshToken(oldRefreshToken);
			
			String memberEmail = jwtProvider.getMemberEmailFromToken(oldRefreshToken);
			Member member = memberMapper.findByEmail(memberEmail)
										.orElseThrow(() -> new CustomException(ErrorCode.NOT_FOUND));
			
			String roleName = Role.findByCode(member.getMemberGradeCode()).name();
			
			String newAccessToken = jwtProvider.createAccessToken(memberEmail , roleName);
			String newRefreshToken = jwtProvider.createRefreshToken(memberEmail);
			
			Date expiratitonDate = jwtProvider.getExpirationDate(newRefreshToken);
			SimpleDateFormat datetimeFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
			
			authMapper.saveRefreshToken(newRefreshToken, member.getMemberId(), datetimeFormat.format(expiratitonDate));
			
			return ReissueResponse.builder()
								  .accessToken(newAccessToken)
								  .tokenType("Bearer")
								  .refreshToken(newRefreshToken)
								  .build();
		}
	
	public void sendPasswordResetEmail(RequestResetPassword requestResetPassword) {
		String email = requestResetPassword.getMemberEmail();
		
		Member member = memberMapper.findByEmail(email)
									.orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
		
		String tokenValue = UUID.randomUUID().toString();
		LocalDateTime expiryDate = LocalDateTime.now().plusHours(1);
		
		Password resetToken = new Password(tokenValue , member , expiryDate);
		authMapper.save(resetToken);
		
		emailService.sendPasswordResetEmail(member.getMemberEmail(), tokenValue);
	}
	
	public void resetPassword(ResetPassword resetPassword) {
		
		String tokenValue = resetPassword.getToken();
		String newPassword = resetPassword.getNewPassword();
		String confirmPassword = resetPassword.getConfirmNewPassword();
		
		if(!newPassword.equals(confirmPassword)) {
			throw new CustomException(ErrorCode.PASSWORD_MISMATCH);
		}
		Password token = authMapper.findByToken(tokenValue)
								   .orElseThrow(() -> new CustomException(ErrorCode.INVALID_TOKEN));
		
		if(token.isExpired()) {
			authMapper.deleteById(token.getId());
			throw new CustomException(ErrorCode.EXPIRED_TOKEN);
		}
		Member member = token.getMember();
		if(member == null || member.getMemberId() == null) {
			throw new CustomException(ErrorCode.USER_NOT_FOUND);
		}
		String encodedPassword = passwordEncoder.encode(newPassword);
		memberMapper.updatePassword(member.getMemberId(), encodedPassword);
		authMapper.deleteById(token.getId());
	}
}