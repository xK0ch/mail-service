package de.fynnkoch.mailservice.mail;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

class MailServiceTest {

    private final JavaMailSender mailSender = mock(JavaMailSender.class);
    private final MailService mailService = new MailService(mailSender, "noreply@example.com");

    @Test
    void contactMessageSkipsBlankOptionalFields() {
        mailService.sendContactMessage(new ContactRequest("Max", "max@example.com", " ", "0123", "Hallo"));

        ArgumentCaptor<SimpleMailMessage> sent = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(sent.capture());
        assertThat(sent.getValue().getFrom()).isEqualTo("noreply@example.com");
        assertThat(sent.getValue().getTo()).containsExactly("mail@fynn-koch.de");
        assertThat(sent.getValue().getReplyTo()).isEqualTo("max@example.com");
        assertThat(sent.getValue().getSubject()).isEqualTo("Kontaktanfrage von Max");
        assertThat(sent.getValue().getText()).isEqualTo("""
                Name: Max
                E-Mail: max@example.com
                Telefon: 0123

                Nachricht:
                Hallo""");
    }
}
