package de.fynnkoch.mailservice.mail;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "Mail", description = "Email sending")
public class MailController {

    private final MailService mailService;

    public MailController(MailService mailService) {
        this.mailService = mailService;
    }

    @PostMapping("/contact")
    @Operation(operationId = "sendContactMessage", summary = "Send contact message",
            description = "Sends a contact form message to the configured recipient (public, fixed recipient).")
    public void sendContactMessage(@Valid @RequestBody ContactRequest request) {
        mailService.sendContactMessage(request);
    }

    @PostMapping("/send")
    @Operation(operationId = "sendMail", summary = "Send transactional email",
            description = "Sends an email to an arbitrary recipient. Internal use only: requires a valid "
                    + "'X-Api-Key' header. Reachable only over the internal Docker network.")
    public void sendMail(@Valid @RequestBody SendMailRequest request) {
        mailService.sendMail(request);
    }
}
