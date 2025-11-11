package com.bandmate.common.interceptor;

import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.StringJoiner;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.util.ContentCachingRequestWrapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class LogInterceptor implements HandlerInterceptor{
	@Override
	public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex)
			throws Exception {
		// localhost/member?id=ksmartid1&pw=ksmartpw1
		Set<String> paramKey = request.getParameterMap().keySet(); // id, pw
		
		// id:ksmartid1, pw:ksmartpw1
		var param = new StringJoiner(", ");
		
		// id: ksmartid1, pw: ksmartpw1
		for(String key : paramKey) {
			param.add(key + ": " + request.getParameter(key));
		}
		
		String requestBody = null;
		// 1단계의 Filter에서 래핑된 request인지 확인
        if (request instanceof ContentCachingRequestWrapper) {
            ContentCachingRequestWrapper wrappedRequest = (ContentCachingRequestWrapper) request;
            
            // 캐시된 바이트 배열을 가져옴
            byte[] content = wrappedRequest.getContentAsByteArray();
            
            if (content.length > 0) {
                try {
                    requestBody = new String(content, StandardCharsets.UTF_8);
                    
                } catch (Exception e) {
                    log.error("Failed to log request body", e);
                }
            }
        }
		
		log.info("=======================Access Log Start===========================");
		log.info("PORT 		:::: 		{}", request.getLocalPort());
		log.info("SERVERNAME 		:::: 		{}", request.getServerName());
		log.info("HTTP METHOD 	:::: 		{}", request.getMethod());
		log.info("URI 		:::: 		{}", request.getRequestURI());
		log.info("CLIENT IP 		:::: 		{}", request.getRemoteAddr());
		if(param.length() > 0) {			
			log.info("PARAMETER 		:::: 		{}", param);
		}
		if(requestBody != null) {
			log.info("Request Body 	:::: 		{}", requestBody.replace(" ", "").replace("\n", "").replace("\t",""));
		}
		log.info("=======================Access Log End=============================");
				
		
		HandlerInterceptor.super.afterCompletion(request, response, handler, ex);
	}

}
