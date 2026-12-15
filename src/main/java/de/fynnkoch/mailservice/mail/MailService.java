package de.fynnkoch.mailservice.mail;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {

    private static final String CONTACT_RECIPIENT = "mail@fynn-koch.de";

    private final JavaMailSender mailSender;
    private final String fromAddress;

    public MailService(
            JavaMailSender mailSender,
            @Value("${spring.mail.username}") String fromAddress) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    public void sendContactMessage(ContactRequest request) {
        String body = "Name: " + request.name() + "\n"
                + "E-Mail: " + request.email() + "\n"
                + optionalLine("Organisation", request.organisation())
                + optionalLine("Telefon", request.phone())
                + "\nNachricht:\n" + request.message();

        SimpleMailMessage mail = newMail(CONTACT_RECIPIENT, "Kontaktanfrage von " + request.name(), body);
        mail.setReplyTo(request.email());
        mailSender.send(mail);
    }

    /**
     * Sends a transactional email to an arbitrary recipient. Intended for internal,
     * server-to-server use only; the {@code /api/send} endpoint is protected by an API key
     * so this cannot be abused as an open relay.
     */
    public void sendMail(SendMailRequest request) {
        mailSender.send(newMail(request.to(), request.subject(), request.body()));
    }

    private SimpleMailMessage newMail(String to, String subject, String text) {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(fromAddress);
        mail.setTo(to);
        mail.setSubject(subject);
        mail.setText(text);
        return mail;
    }

    private static String optionalLine(String label, String value) {
        return value == null || value.isBlank() ? "" : label + ": " + value + "\n";
    }
}
