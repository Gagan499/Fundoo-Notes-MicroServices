package com.example.ApiGateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"jwt.secret=test-gateway-secret-key-at-least-32-bytes",
		"jwt.expiration=3600000",
		"jwt.reset-expiration=900000"
})
class ApiGatewayApplicationTests {

	@Test
	void contextLoads() {
	}

}
