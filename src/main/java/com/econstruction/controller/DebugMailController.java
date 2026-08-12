package com.econstruction.controller;

import com.econstruction.constants.ApiPaths;
import com.econstruction.constants.MailConstants;
import com.econstruction.dto.debug.MailAttachmentTestRequest;
import com.econstruction.dto.debug.MailTestRequest;
import com.econstruction.service.EmailService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping(ApiPaths.API_DEBUG_MAIL)
@RequiredArgsConstructor
public class DebugMailController {

    private final EmailService emailService;

    @PostMapping(ApiPaths.DEBUG_MAIL_TEST)
    public ResponseEntity<Map<String, String>> sendTestEmail(@Valid @RequestBody MailTestRequest request) {
        emailService.sendSimpleEmail(
                request.to(),
                MailConstants.TEST_EMAIL_SUBJECT,
                MailConstants.TEST_EMAIL_BODY_PREFIX + LocalDateTime.now()
        );
        return ResponseEntity.ok(Map.of(MailConstants.RESPONSE_MESSAGE_KEY, MailConstants.TEST_EMAIL_SENT_PREFIX + request.to()));
    }

    @PostMapping(ApiPaths.DEBUG_MAIL_TEST_ATTACHMENT)
    public ResponseEntity<Map<String, String>> sendTestEmailWithAttachment(
            @Valid @RequestBody MailAttachmentTestRequest request
    ) {
        emailService.sendReportToCitizen(
                request.to(),
                MailConstants.TEST_ATTACHMENT_EMAIL_SUBJECT,
                MailConstants.TEST_ATTACHMENT_EMAIL_BODY_PREFIX + LocalDateTime.now(),
                new File(request.filePath())
        );
        return ResponseEntity.ok(Map.of(MailConstants.RESPONSE_MESSAGE_KEY, MailConstants.TEST_ATTACHMENT_EMAIL_SENT_PREFIX + request.to()));
    }
}
