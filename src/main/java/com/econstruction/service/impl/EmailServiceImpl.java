package com.econstruction.service.impl;

import com.econstruction.constants.AppProperties;
import com.econstruction.constants.MailConstants;
import com.econstruction.constants.MessageKeys;
import com.econstruction.entity.BuildingPermitApplication;
import com.econstruction.entity.Citizen;
import com.econstruction.exception.BadRequestException;
import com.econstruction.service.EmailService;
import jakarta.annotation.PostConstruct;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final MessageSource messageSource;

    @Value(AppProperties.MAIL_ENABLED)
    private boolean mailEnabled;

    @Value(AppProperties.MAIL_USERNAME)
    private String from;

    @Value(AppProperties.MAIL_HOST)
    private String host;

    @Value(AppProperties.MAIL_PORT)
    private int port;

    @Value(AppProperties.MAIL_PASSWORD)
    private String password;

    @PostConstruct
    void logMailConfiguration() {
        log.info(MailConstants.LOG_MAIL_ENABLED, mailEnabled);
        log.info(MailConstants.LOG_MAIL_HOST, host);
        log.info(MailConstants.LOG_MAIL_PORT, port);
        log.info(MailConstants.LOG_MAIL_USERNAME_CONFIGURED, from != null && !from.isBlank());
        log.info(MailConstants.LOG_MAIL_PASSWORD_CONFIGURED, password != null && !password.isBlank());
    }

    @Override
    public void sendSimpleEmail(String to, String subject, String body) {
        validateMailEnabled();
        validateRecipient(to);

        log.info(MailConstants.LOG_SENDING_SIMPLE_EMAIL, to);
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            if (from != null && !from.isBlank()) {
                message.setFrom(from);
            }
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info(MailConstants.LOG_SIMPLE_EMAIL_SENT, to);
        } catch (MailException ex) {
            log.error(MailConstants.LOG_SIMPLE_EMAIL_FAILED, to, ex);
            throw new BadRequestException(MailConstants.ERROR_TEST_EMAIL_SEND_FAILED + ex.getMessage());
        }
    }

    @Override
    public void sendReportToCitizen(String to, String subject, String body, File attachment) {
        validateMailEnabled();
        validateRecipient(to);
        if (attachment == null) {
            throw new BadRequestException(MailConstants.ERROR_REPORT_ATTACHMENT_MISSING);
        }
        Path attachmentPath = attachment.toPath();
        log.info(MailConstants.LOG_SENDING_REPORT_EMAIL, to);
        log.info(MailConstants.LOG_REPORT_ATTACHMENT_PATH, attachmentPath.toAbsolutePath());

        if (!Files.exists(attachmentPath) || !Files.isReadable(attachmentPath)) {
            throw new BadRequestException(MailConstants.ERROR_REPORT_ATTACHMENT_UNREADABLE);
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, MailConstants.UTF_8);
            if (from != null && !from.isBlank()) {
                helper.setFrom(from);
            }
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, false);
            helper.addAttachment(attachment.getName(), new FileSystemResource(attachment));
            mailSender.send(message);
            log.info(MailConstants.LOG_REPORT_EMAIL_SENT, to);
        } catch (MessagingException | MailException ex) {
            log.error(MailConstants.LOG_REPORT_EMAIL_FAILED, to, ex);
            throw new BadRequestException(MailConstants.ERROR_REPORT_EMAIL_SEND_FAILED + ex.getMessage());
        }
    }

    @Override
    public void sendApprovedApplicationEmail(BuildingPermitApplication application, File attachment) {
        Citizen citizen = validateBusinessEmailData(application);
        Locale locale = resolveCitizenLocale(citizen);
        log.info(MailConstants.LOG_REPORT_EMAIL_LOCALE, citizen.getEmail(), locale);
        String subject = translate(MessageKeys.EMAIL_APPROVED_SUBJECT, locale);
        String body = buildApprovedEmailBody(citizen, application, locale, attachment != null);

        if (attachment == null) {
            sendSimpleEmail(citizen.getEmail(), subject, body);
            return;
        }
        sendReportToCitizen(citizen.getEmail(), subject, body, attachment);
    }

    @Override
    public void sendRejectedApplicationEmail(BuildingPermitApplication application, String rejectionReason) {
        Citizen citizen = validateBusinessEmailData(application);
        Locale locale = resolveCitizenLocale(citizen);
        String subject = translate(MessageKeys.EMAIL_REJECTED_SUBJECT, locale);
        String body = buildRejectedEmailBody(citizen, application, rejectionReason, locale);
        sendSimpleEmail(citizen.getEmail(), subject, body);
    }

    private String buildApprovedEmailBody(
            Citizen citizen,
            BuildingPermitApplication application,
            Locale locale,
            boolean hasAttachment
    ) {
        return String.join(
                "\n\n",
                translate(MessageKeys.EMAIL_COMMON_GREETING, locale, citizen.getFirstName()),
                translate(MessageKeys.EMAIL_APPROVED_BODY, locale),
                translate(MessageKeys.EMAIL_APPROVED_REFERENCE, locale, application.getReference()),
                translate(hasAttachment
                        ? MessageKeys.EMAIL_APPROVED_ATTACHMENT
                        : MessageKeys.EMAIL_APPROVED_NO_ATTACHMENT, locale),
                translate(MessageKeys.EMAIL_COMMON_SIGNATURE, locale)
        );
    }

    private String buildRejectedEmailBody(
            Citizen citizen,
            BuildingPermitApplication application,
            String rejectionReason,
            Locale locale
    ) {
        String reason = rejectionReason != null && !rejectionReason.isBlank()
                ? translate(MessageKeys.EMAIL_REJECTED_REASON, locale, rejectionReason)
                : translate(MessageKeys.EMAIL_REJECTED_NO_REASON, locale);

        return String.join(
                "\n\n",
                translate(MessageKeys.EMAIL_COMMON_GREETING, locale, citizen.getFirstName()),
                translate(MessageKeys.EMAIL_REJECTED_BODY, locale),
                translate(MessageKeys.EMAIL_REJECTED_REFERENCE, locale, application.getReference()),
                reason,
                translate(MessageKeys.EMAIL_COMMON_SIGNATURE, locale)
        );
    }

    private Citizen validateBusinessEmailData(BuildingPermitApplication application) {
        Citizen citizen = application == null ? null : application.getCitizen();
        if (citizen == null || citizen.getEmail() == null || citizen.getEmail().isBlank()) {
            throw new BadRequestException(MessageKeys.EMAIL_MISSING_RECIPIENT);
        }
        if (application.getReference() == null || application.getReference().isBlank()) {
            throw new BadRequestException(MessageKeys.EMAIL_MISSING_REFERENCE);
        }
        return citizen;
    }

    private Locale resolveCitizenLocale(Citizen citizen) {
        if (citizen != null && citizen.getPreferredLanguage() != null) {
            return citizen.getPreferredLanguage().toLocale();
        }
        return Locale.FRENCH;
    }

    private String translate(String key, Locale locale, Object... arguments) {
        return messageSource.getMessage(key, arguments, locale);
    }

    private void validateMailEnabled() {
        if (!mailEnabled) {
            log.warn(MailConstants.LOG_EMAIL_DISABLED);
            throw new BadRequestException(MailConstants.ERROR_MAIL_DISABLED);
        }
        if (from == null || from.isBlank()) {
            log.error(MailConstants.LOG_MAIL_USERNAME_EMPTY);
            throw new BadRequestException(MailConstants.ERROR_MAIL_USERNAME_EMPTY);
        }
        if (password == null || password.isBlank()) {
            log.error(MailConstants.LOG_MAIL_PASSWORD_EMPTY);
            throw new BadRequestException(MailConstants.ERROR_MAIL_PASSWORD_EMPTY);
        }
    }

    private void validateRecipient(String to) {
        if (to == null || to.isBlank()) {
            throw new BadRequestException(MailConstants.ERROR_RECIPIENT_REQUIRED);
        }
    }
}
