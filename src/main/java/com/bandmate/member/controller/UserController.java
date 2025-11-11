package com.bandmate.member.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class UserController {

	@GetMapping("/info")
	public Map<String, String> getUserInfo(@RequestParam(name = "id") String userId) {
		
		var userInfo = new HashMap<String, String>();
		userInfo.put("userId", userId);
		
		return userInfo;
	}
}
