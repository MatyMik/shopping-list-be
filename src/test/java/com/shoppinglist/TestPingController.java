package com.shoppinglist;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("test")
class TestPingController {

	@GetMapping("/test/ping")
	String ping() {
		return "pong";
	}
}

