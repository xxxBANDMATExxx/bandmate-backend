package com.bandmate.common.filter;

import java.io.IOException;

import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingRequestWrapper;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class RequestCachingFilter implements Filter{

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest httpServletRequest = (HttpServletRequest) request;
        // 2. ContentCachingRequestWrapper로 래핑
        // (JSON이나 특정 Content-Type만 래핑하도록 조건을 추가할 수도 있습니다)
        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(httpServletRequest);

        // 3. 래핑된 request를 다음 필터(및 인터셉터, 컨트롤러)로 전달
        chain.doFilter(wrappedRequest, response);
		
	}
}
