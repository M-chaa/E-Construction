package com.econstruction.service.impl;

import com.econstruction.constants.MessageKeys;
import com.econstruction.entity.BuildingPermitApplication;
import com.econstruction.entity.Citizen;
import com.econstruction.enums.PreferredLanguage;
import com.econstruction.exception.BadRequestException;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.context.i18n.LocaleContextHolder;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class EmailServiceImplTest {

    private static final Locale ARABIC = Locale.forLanguageTag("ar");

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private MessageSource messageSource;

    @Mock
    private BuildingPermitApplication application;

    @Mock
    private Citizen citizen;

    @TempDir
    private Path tempDir;

    private EmailServiceImpl emailService;

    @BeforeEach
    void setUp() {
        emailService = new EmailServiceImpl(mailSender, messageSource);
        ReflectionTestUtils.setField(emailService, "mailEnabled", true);
        ReflectionTestUtils.setField(emailService, "from", "sender@econstruction.test");
        ReflectionTestUtils.setField(emailService, "password", "configured");

        lenient().when(application.getCitizen()).thenReturn(citizen);
        lenient().when(application.getReference()).thenReturn("APP-2026-001");
        lenient().when(citizen.getFirstName()).thenReturn("Amine");
        lenient().when(citizen.getEmail()).thenReturn("citizen@example.com");
        lenient().when(messageSource.getMessage(anyString(), any(Object[].class), any(Locale.class)))
                .thenAnswer(invocation -> message(
                        invocation.getArgument(0),
                        invocation.getArgument(1),
                        invocation.getArgument(2)
                ));
    }

    @AfterEach
    void clearRequestLocale() {
        LocaleContextHolder.resetLocaleContext();
    }

    @Test
    void sendsApprovedReportInFrenchWithAttachment() throws Exception {
        when(citizen.getPreferredLanguage()).thenReturn(PreferredLanguage.FRENCH);
        LocaleContextHolder.setLocale(ARABIC);
        MimeMessage mimeMessage = new JavaMailSenderImpl().createMimeMessage();
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        File attachment = createAttachment();

        emailService.sendApprovedApplicationEmail(application, attachment);

        verify(mailSender).send(mimeMessage);
        assertEquals("Approbation de votre demande", mimeMessage.getSubject());
        String body = firstBodyPart(mimeMessage);
        assertTrue(body.contains("Bonjour Amine,"));
        assertTrue(body.contains("La demande APP-2026-001 est approuvée."));
        assertTrue(body.contains("Permis en pièce jointe."));
        assertTrue(body.contains("L’équipe E-Construction"));
        MimeMultipart multipart = (MimeMultipart) mimeMessage.getContent();
        assertEquals(2, multipart.getCount());
        assertEquals(attachment.getName(), multipart.getBodyPart(1).getFileName());
        verify(messageSource).getMessage(
                eq(MessageKeys.EMAIL_APPROVED_SUBJECT),
                any(Object[].class),
                eq(Locale.FRENCH)
        );
    }

    @Test
    void sendsApprovedReportInArabic() throws Exception {
        when(citizen.getPreferredLanguage()).thenReturn(PreferredLanguage.ARABIC);
        LocaleContextHolder.setLocale(Locale.FRENCH);
        MimeMessage mimeMessage = new JavaMailSenderImpl().createMimeMessage();
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        emailService.sendApprovedApplicationEmail(application, createAttachment());

        verify(mailSender).send(mimeMessage);
        assertEquals("الموافقة على الطلب", mimeMessage.getSubject());
        String body = firstBodyPart(mimeMessage);
        assertTrue(body.contains("مرحبًا Amine،"));
        assertTrue(body.contains("تمت الموافقة على الطلب APP-2026-001."));
        assertTrue(body.contains("الرخصة مرفقة."));
        verify(messageSource).getMessage(
                eq(MessageKeys.EMAIL_APPROVED_SUBJECT),
                any(Object[].class),
                eq(ARABIC)
        );
    }

    @Test
    void sendsRejectionInFrenchWithReason() {
        when(citizen.getPreferredLanguage()).thenReturn(PreferredLanguage.FRENCH);

        emailService.sendRejectedApplicationEmail(application, "Plan incomplet");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        SimpleMailMessage sent = captor.getValue();
        assertEquals("Rejet de votre demande", sent.getSubject());
        assertTrue(sent.getText().contains("Motif du rejet : Plan incomplet"));
    }

    @Test
    void sendsRejectionInArabicWithReason() {
        when(citizen.getPreferredLanguage()).thenReturn(PreferredLanguage.ARABIC);

        emailService.sendRejectedApplicationEmail(application, "وثائق ناقصة");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        SimpleMailMessage sent = captor.getValue();
        assertEquals("رفض طلبكم", sent.getSubject());
        assertTrue(sent.getText().contains("سبب الرفض: وثائق ناقصة"));
    }

    @Test
    void fallsBackToFrenchWhenPreferenceIsMissing() {
        when(citizen.getPreferredLanguage()).thenReturn(null);

        emailService.sendRejectedApplicationEmail(application, null);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        assertEquals("Rejet de votre demande", captor.getValue().getSubject());
        assertTrue(captor.getValue().getText().contains("Aucun motif précisé."));
        verify(messageSource).getMessage(
                eq(MessageKeys.EMAIL_REJECTED_SUBJECT),
                any(Object[].class),
                eq(Locale.FRENCH)
        );
    }

    @Test
    void keepsAttachmentValidationForLowLevelReportEmail() {
        assertThrows(
                BadRequestException.class,
                () -> emailService.sendReportToCitizen(
                        "citizen@example.com",
                        "Subject",
                        "Body",
                        null
                )
        );
    }

    private File createAttachment() throws Exception {
        Path attachment = tempDir.resolve("building-permit-APP-2026-001.pdf");
        Files.writeString(attachment, "PDF test");
        return attachment.toFile();
    }

    private String firstBodyPart(MimeMessage mimeMessage) throws Exception {
        return extractText(mimeMessage);
    }

    private String extractText(Part part) throws Exception {
        Object content = part.getContent();
        if (content instanceof String text) {
            return text;
        }
        if (content instanceof Multipart multipart) {
            StringBuilder result = new StringBuilder();
            for (int index = 0; index < multipart.getCount(); index++) {
                result.append(extractText(multipart.getBodyPart(index)));
            }
            return result.toString();
        }
        return "";
    }

    private String message(String key, Object[] arguments, Locale locale) {
        String language = locale.getLanguage();
        String argument = arguments.length == 0 ? "" : String.valueOf(arguments[0]);
        Map<String, String> translations = "ar".equals(language)
                ? arabicTranslations(argument)
                : frenchTranslations(argument);
        return translations.getOrDefault(key, key);
    }

    private Map<String, String> frenchTranslations(String argument) {
        return Map.ofEntries(
                Map.entry(MessageKeys.EMAIL_COMMON_GREETING, "Bonjour " + argument + ","),
                Map.entry(MessageKeys.EMAIL_COMMON_SIGNATURE, "Cordialement,\nL’équipe E-Construction"),
                Map.entry(MessageKeys.EMAIL_APPROVED_SUBJECT, "Approbation de votre demande"),
                Map.entry(MessageKeys.EMAIL_APPROVED_BODY, "Votre demande est approuvée."),
                Map.entry(MessageKeys.EMAIL_APPROVED_REFERENCE, "La demande " + argument + " est approuvée."),
                Map.entry(MessageKeys.EMAIL_APPROVED_ATTACHMENT, "Permis en pièce jointe."),
                Map.entry(MessageKeys.EMAIL_APPROVED_NO_ATTACHMENT, "Permis bientôt disponible."),
                Map.entry(MessageKeys.EMAIL_REJECTED_SUBJECT, "Rejet de votre demande"),
                Map.entry(MessageKeys.EMAIL_REJECTED_BODY, "Votre demande est rejetée."),
                Map.entry(MessageKeys.EMAIL_REJECTED_REFERENCE, "La demande " + argument + " est rejetée."),
                Map.entry(MessageKeys.EMAIL_REJECTED_REASON, "Motif du rejet : " + argument),
                Map.entry(MessageKeys.EMAIL_REJECTED_NO_REASON, "Aucun motif précisé.")
        );
    }

    private Map<String, String> arabicTranslations(String argument) {
        return Map.ofEntries(
                Map.entry(MessageKeys.EMAIL_COMMON_GREETING, "مرحبًا " + argument + "،"),
                Map.entry(MessageKeys.EMAIL_COMMON_SIGNATURE, "مع فائق الاحترام،\nفريق البناء الإلكتروني"),
                Map.entry(MessageKeys.EMAIL_APPROVED_SUBJECT, "الموافقة على الطلب"),
                Map.entry(MessageKeys.EMAIL_APPROVED_BODY, "تمت الموافقة على طلبكم."),
                Map.entry(MessageKeys.EMAIL_APPROVED_REFERENCE, "تمت الموافقة على الطلب " + argument + "."),
                Map.entry(MessageKeys.EMAIL_APPROVED_ATTACHMENT, "الرخصة مرفقة."),
                Map.entry(MessageKeys.EMAIL_APPROVED_NO_ATTACHMENT, "ستتوفر الرخصة قريبًا."),
                Map.entry(MessageKeys.EMAIL_REJECTED_SUBJECT, "رفض طلبكم"),
                Map.entry(MessageKeys.EMAIL_REJECTED_BODY, "تم رفض طلبكم."),
                Map.entry(MessageKeys.EMAIL_REJECTED_REFERENCE, "تم رفض الطلب " + argument + "."),
                Map.entry(MessageKeys.EMAIL_REJECTED_REASON, "سبب الرفض: " + argument),
                Map.entry(MessageKeys.EMAIL_REJECTED_NO_REASON, "لم يتم تحديد السبب.")
        );
    }
}
