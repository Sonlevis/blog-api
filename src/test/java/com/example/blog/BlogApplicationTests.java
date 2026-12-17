package com.example.blog;

import org.springframework.test.context.ActiveProfiles;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@ActiveProfiles({ "dev", "test" })
class BlogApplicationTests {

	@Test
	void contextLoads() {
	}

}
