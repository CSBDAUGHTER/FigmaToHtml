package com.figma.tohtml;

import com.figma.tohtml.service.FigmaConverterService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

/**
 * Integration tests for the Figma to HTML application
 */
@SpringBootTest
@ActiveProfiles("test")
class FigmaToHtmlApplicationTests {

    @MockBean
    private FigmaConverterService converterService;

    @Test
    void contextLoads() {
        // Test that the Spring context loads successfully
    }
}
