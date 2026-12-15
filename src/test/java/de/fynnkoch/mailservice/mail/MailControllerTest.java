package de.fynnkoch.mailservice.mail;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@WebMvcTest(controllers = MailController.class, properties = "mail.api-key=test-key")
class MailControllerTest {

    private static final String SEND_BODY = """
            {"to":"user@example.com","subject":"Hi","body":"Hello there"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MailService mailService;

    @Test
    void contactEndpointIsPublicAndSendsMessage() throws Exception {
        postJson("/api/contact", null, """
                {"name":"Max","email":"max@example.com","message":"Hallo"}
                """).andExpect(status().isOk());

        verify(mailService).sendContactMessage(any(ContactRequest.class));
    }

    @Test
    void contactEndpointRejectsInvalidEmail() throws Exception {
        postJson("/api/contact", null, """
                {"name":"Max","email":"not-an-email","message":"Hallo"}
                """).andExpect(status().isBadRequest());
    }

    @Test
    void sendRejectsRequestWithoutApiKey() throws Exception {
        postJson("/api/send", null, SEND_BODY).andExpect(status().isUnauthorized());

        verify(mailService, never()).sendMail(any(SendMailRequest.class));
    }

    @Test
    void sendRejectsRequestWithWrongApiKey() throws Exception {
        postJson("/api/send", "wrong", SEND_BODY).andExpect(status().isUnauthorized());

        verify(mailService, never()).sendMail(any(SendMailRequest.class));
    }

    @Test
    void sendAcceptsRequestWithValidApiKey() throws Exception {
        postJson("/api/send", "test-key", SEND_BODY).andExpect(status().isOk());

        verify(mailService).sendMail(any(SendMailRequest.class));
    }

    @Test
    void sendRejectsInvalidRecipient() throws Exception {
        postJson("/api/send", "test-key", """
                {"to":"not-an-email","subject":"Hi","body":"Hello"}
                """).andExpect(status().isBadRequest());

        verify(mailService, never()).sendMail(any(SendMailRequest.class));
    }

    private ResultActions postJson(String path, String apiKey, String json) throws Exception {
        var request = post(path).contentType(MediaType.APPLICATION_JSON).content(json);
        if (apiKey != null) {
            request.header("X-Api-Key", apiKey);
        }
        return mockMvc.perform(request);
    }
}
