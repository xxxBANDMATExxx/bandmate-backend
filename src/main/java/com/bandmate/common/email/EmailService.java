package com.bandmate.common.email;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.bandmate.exception.CustomException;
import com.bandmate.exception.ErrorCode;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {
	private final JavaMailSender mailSender;
	
	@Value("${spring.mail.username}")
	private String fromAddress;
	
	public void sendPasswordResetEmail(String toEmail, String token) {
		String osName = System.getProperty("os.name");
		
		String domain = "http://localhost:5173";
		if(!StringUtils.hasLength(osName) && osName.toLowerCase().contains("linux")) {
			domain = "https://bandmate.store";
		}
		String resetUrl = domain + "/auth/reset-password?token=" + token;
		
		String subject = "[Bandmate] 비밀번호 재설정 링크입니다.";
		String content = buildResetEmailHtml(resetUrl);
		
		sendEmail(toEmail, subject, content);
	}
	
	private void sendEmail(String toEmail, String subject, String content) {
		try {
			MimeMessage mimeMessage = mailSender.createMimeMessage();
			
			MimeMessageHelper helper = new MimeMessageHelper(mimeMessage , "utf-8");
			
			helper.setFrom(fromAddress);      // 보내는 사람
            helper.setTo(toEmail);            // 받는 사람
            helper.setSubject(subject);       // 제목
            helper.setText(content, true);
            
            mailSender.send(mimeMessage); 	  // 메일 발송
            log.info("이메일 발송 성공: {}", toEmail);
		}   catch (MessagingException e) {
            	log.error("이메일 발송 실패 - to: {}, error: {}", toEmail, e.getMessage());
           
            	throw new CustomException(ErrorCode.EMAIL_SEND_ERROR);
		}
	}
	private String buildResetEmailHtml(String resetUrl) {
        return "<div style='max-width: 600px; margin: 20px auto; padding: 30px; border: 1px solid #eee; border-radius: 8px; font-family: Arial, sans-serif;'>"
             + "  <h1 style='color: #333; text-align: center; border-bottom: 2px solid #eee; padding-bottom: 20px;'>Bandmate</h1>"
             + "  <h2 style='color: #555; font-size: 24px; margin-top: 30px;'>비밀번호 재설정</h2>"
             + "  <p style='font-size: 16px; color: #666; line-height: 1.6;'>"
             + "    비밀번호 재설정을 요청하셨습니다.<br>"
             + "    아래 버튼을 클릭하여 비밀번호 변경을 완료해 주세요."
             + "  </p>"
             + "  <div style='text-align: center; margin: 40px 0;'>"
             + "    <a href='" + resetUrl + "' "
             + "       style='background-color: #007bff; color: white; padding: 14px 28px; "
             + "              text-decoration: none; border-radius: 5px; font-size: 16px; font-weight: bold;'>"
             + "      비밀번호 재설정하기"
             + "    </a>"
             + "  </div>"
             + "  <p style='font-size: 14px; color: #888;'>"
             + "    이 링크는 1시간 동안 유효합니다.<br>"
             + "    만약 이 요청을 하신 적이 없다면 이 이메일을 무시해 주세요."
             + "  </p>"
             + "</div>";
	    }
	}