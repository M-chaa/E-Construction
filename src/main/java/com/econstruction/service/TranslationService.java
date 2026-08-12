package com.econstruction.service;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TranslationService {

    private final MessageSource messageSource;

    public String translate(String key, Object... arguments) {
        return messageSource.getMessage(
                key,
                arguments,
                key,
                LocaleContextHolder.getLocale()
        );
    }
}
