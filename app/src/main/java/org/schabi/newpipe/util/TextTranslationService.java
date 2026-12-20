package org.schabi.newpipe.util;

import android.content.Context;
import android.text.Html;

import androidx.preference.PreferenceManager;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import org.json.JSONObject;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public final class TextTranslationService {
    public static final String[] LANGUAGE_NAMES = {
            "English", "Hindi", "Chinese (Simplified)", "Chinese (Traditional)",
            "Japanese", "Korean", "Spanish", "French", "German", "Portuguese",
            "Russian", "Arabic", "Bengali", "Tamil", "Telugu", "Marathi",
            "Indonesian", "Thai", "Vietnamese", "Turkish", "Italian", "Dutch"
    };
    public static final String[] LANGUAGE_CODES = {
            "en", "hi", "zh-CN", "zh-TW", "ja", "ko", "es", "fr", "de", "pt",
            "ru", "ar", "bn", "ta", "te", "mr", "id", "th", "vi", "tr", "it", "nl"
    };

    private static final int MAX_QUERY_LENGTH = 450;
    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .callTimeout(45, TimeUnit.SECONDS)
            .build();

    private static final String PREFERRED_TARGET_LANGUAGE_KEY =
            "text_translation_target_language";

    private TextTranslationService() { }

    /**
     * Returns the saved translation target, or the app language on first use.
     * English is used only when the app language is not supported by this translator.
     *
     * @param context context used to access the saved preference
     * @return the preferred supported translation language code
     */
    public static String getPreferredTargetLanguage(final Context context) {
        final String savedLanguage = PreferenceManager.getDefaultSharedPreferences(context)
                .getString(PREFERRED_TARGET_LANGUAGE_KEY, null);
        if (isSupportedLanguage(savedLanguage)) {
            return savedLanguage;
        }

        final Locale appLocale = Localization.getAppLocale();
        final String languageTag = appLocale.toLanguageTag();
        for (final String languageCode : LANGUAGE_CODES) {
            if (languageCode.equalsIgnoreCase(languageTag)) {
                return languageCode;
            }
        }
        for (final String languageCode : LANGUAGE_CODES) {
            final String baseLanguage = languageCode.split("-")[0];
            if (baseLanguage.equalsIgnoreCase(appLocale.getLanguage())) {
                return languageCode;
            }
        }
        return "en";
    }

    public static int getPreferredTargetLanguageIndex(final Context context) {
        final String preferredLanguage = getPreferredTargetLanguage(context);
        for (int i = 0; i < LANGUAGE_CODES.length; i++) {
            if (LANGUAGE_CODES[i].equalsIgnoreCase(preferredLanguage)) {
                return i;
            }
        }
        return 0;
    }

    public static String getLanguageName(final String languageCode) {
        for (int i = 0; i < LANGUAGE_CODES.length; i++) {
            if (LANGUAGE_CODES[i].equalsIgnoreCase(languageCode)) {
                return LANGUAGE_NAMES[i];
            }
        }
        return languageCode;
    }

    public static void setPreferredTargetLanguage(final Context context,
                                                  final String languageCode) {
        if (isSupportedLanguage(languageCode)) {
            PreferenceManager.getDefaultSharedPreferences(context).edit()
                    .putString(PREFERRED_TARGET_LANGUAGE_KEY, languageCode)
                    .apply();
        }
    }

    private static boolean isSupportedLanguage(final String languageCode) {
        if (languageCode == null) {
            return false;
        }
        for (final String supportedCode : LANGUAGE_CODES) {
            if (supportedCode.equalsIgnoreCase(languageCode)) {
                return true;
            }
        }
        return false;
    }

    public static String translate(final String sourceText, final String sourceLanguage,
                                   final String targetLanguage) throws Exception {
        if (sourceText == null || sourceText.trim().isEmpty()) {
            return sourceText == null ? "" : sourceText;
        }
        final StringBuilder translated = new StringBuilder();
        int offset = 0;
        while (offset < sourceText.length()) {
            if (Character.isWhitespace(sourceText.charAt(offset))) {
                translated.append(sourceText.charAt(offset));
                offset++;
                continue;
            }

            int end = Math.min(offset + MAX_QUERY_LENGTH, sourceText.length());
            if (end < sourceText.length()) {
                final int boundary = sourceText.lastIndexOf(' ', end);
                if (boundary > offset + 100) {
                    end = boundary;
                }
            }

            final String chunk = sourceText.substring(offset, end).trim();
            if (!chunk.isEmpty()) {
                translated.append(translateChunk(chunk, sourceLanguage, targetLanguage));
            }
            offset = end;
        }
        return translated.toString();
    }

    private static String translateChunk(final String text, final String sourceLanguage,
                                          final String targetLanguage) throws Exception {
        final String query = URLEncoder.encode(text, StandardCharsets.UTF_8.name());
        final String normalizedSource = sourceLanguage == null || sourceLanguage.isBlank()
                || "auto".equalsIgnoreCase(sourceLanguage)
                ? "autodetect" : sourceLanguage;
        final String pair = URLEncoder.encode(normalizedSource + "|" + targetLanguage,
                StandardCharsets.UTF_8.name());
        final Request request = new Request.Builder()
                .url("https://api.mymemory.translated.net/get?q=" + query + "&langpair=" + pair)
                .header("User-Agent", "NewPipe translation")
                .build();
        try (Response response = CLIENT.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new IOException("Translation HTTP " + response.code());
            }
            final JSONObject json = new JSONObject(response.body().string());
            if (json.optInt("responseStatus", 200) != 200) {
                throw new IOException("Translation service rejected the request");
            }
            final String result = json.getJSONObject("responseData").getString("translatedText");
            return Html.fromHtml(result).toString();
        }
    }
}
