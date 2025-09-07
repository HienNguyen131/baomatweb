// src/main/java/vn/clickwork/web/MailTestController.java
package vn.clickwork;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.clickwork.service.impl.EmailService;

@RestController
public class MailTestController {

    private final EmailService emailService;

    public MailTestController(EmailService emailService) {
        this.emailService = emailService;
    }

    @GetMapping("/_mail_test")
    public ResponseEntity<?> test(@RequestParam String to) {
        try {
            emailService.sendOTPEmail(to);
            return ResponseEntity.ok("sent");
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(500).body(ex.getMessage());
        }
    }
}
