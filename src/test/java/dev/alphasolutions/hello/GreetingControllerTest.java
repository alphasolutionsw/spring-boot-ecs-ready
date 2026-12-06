package dev.alphasolutions.hello;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GreetingController.class)
@TestPropertySource(properties = "app.greeting=Hi")
class GreetingControllerTest {

    @Autowired
    MockMvc mvc;

    @Test
    void usesConfiguredGreeting() throws Exception {
        mvc.perform(get("/api/greetings/Ayesha"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hi, Ayesha!"));
    }

    @Test
    void rejectsNamesWithOddCharacters() throws Exception {
        mvc.perform(get("/api/greetings/{name}", "<script>"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsVeryLongNames() throws Exception {
        mvc.perform(get("/api/greetings/{name}", "a".repeat(41)))
                .andExpect(status().isBadRequest());
    }
}
