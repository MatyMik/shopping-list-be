package com.shoppinglist.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = "app.frontend.origin=http://localhost:5173")
class SecurityBaselineConfigurationTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void permitsRequestsWithoutAuthentication() throws Exception {
		mockMvc.perform(get("/test/ping"))
			.andExpect(status().isOk());
	}

	@Test
	void disablesDefaultFormLoginEndpoint() throws Exception {
		mockMvc.perform(get("/login"))
			.andExpect(status().isNotFound());
	}

	@Test
	void allowsCorsForConfiguredFrontendOrigin() throws Exception {
		mockMvc.perform(options("/test/ping")
				.header("Origin", "http://localhost:5173")
				.header("Access-Control-Request-Method", "GET"))
			.andExpect(status().isOk())
			.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
	}

	@Test
	void rejectsCorsForUnexpectedOrigin() throws Exception {
		mockMvc.perform(options("/test/ping")
				.header("Origin", "http://malicious.example")
				.header("Access-Control-Request-Method", "GET"))
			.andExpect(status().isForbidden());
	}
}

