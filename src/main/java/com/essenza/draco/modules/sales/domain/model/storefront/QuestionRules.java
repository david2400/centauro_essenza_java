package com.essenza.draco.modules.sales.domain.model.storefront;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;

/**
 * Reglas de las preguntas públicas sobre un producto y de sus respuestas. Como en un marketplace, ni la pregunta ni la
 * respuesta pueden llevar datos de contacto (teléfono, correo, enlaces, redes): la venta y el pago pasan por la tienda,
 * que es lo que protege al comprador.
 */
public final class QuestionRules {

    public static final int QUESTION_MIN = 8;
    public static final int QUESTION_MAX = 500;
    public static final int ANSWER_MIN = 2;
    public static final int ANSWER_MAX = 1000;

    static final String CONTACT_MESSAGE =
            "Por seguridad no incluyas datos de contacto (teléfono, correo, enlaces ni redes sociales).";

    private static final Pattern CONTROL = Pattern.compile("[\\p{Cntrl}&&[^\\n]]");
    private static final Pattern SPACES = Pattern.compile("[ \\t\\x0B\\f\\r]+");
    private static final Pattern BLANK_LINES = Pattern.compile("\\n{3,}");
    private static final Pattern EMAIL = Pattern.compile("[^\\s@]+\\s*(@|\\(at\\)|\\[at\\]| arroba )\\s*[^\\s@]+\\.[a-z]{2,}");
    private static final Pattern URL = Pattern.compile("(https?://|www\\.|\\b[a-z0-9-]+\\.(com|co|net|org|me|ly|shop|store|link|io)\\b)");
    /** 7 o más dígitos seguidos, aunque vengan separados por espacios, puntos, guiones o paréntesis. */
    private static final Pattern PHONE = Pattern.compile("(\\d[\\s.\\-()]*){7,}");
    private static final Pattern HANDLE = Pattern.compile("(^|\\s)@[a-z0-9_.]{3,}");
    private static final Pattern NETWORKS = Pattern.compile(
            "\\b(whats\\s*app|wasap|wsp|telegram|instagram|insta|facebook|fb|tiktok|signal|escribeme al|llamame al|mi numero|mi correo)\\b");

    private QuestionRules() {
    }

    public static String question(String text) {
        return checked(text, QUESTION_MIN, QUESTION_MAX, "La pregunta");
    }

    public static String answer(String text) {
        return checked(text, ANSWER_MIN, ANSWER_MAX, "La respuesta");
    }

    /** ¿Lleva algo que sirva para contactarse por fuera de la tienda? */
    public static boolean hasContactData(String text) {
        if (text == null) {
            return false;
        }
        String plain = Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
        return EMAIL.matcher(plain).find() || URL.matcher(plain).find() || PHONE.matcher(plain).find()
                || HANDLE.matcher(plain).find() || NETWORKS.matcher(plain).find();
    }

    /** Texto limpio: sin caracteres de control, espacios repetidos ni más de una línea en blanco seguida. */
    static String clean(String text) {
        if (text == null) {
            return "";
        }
        String s = CONTROL.matcher(text.replace("\r\n", "\n")).replaceAll(" ");
        s = SPACES.matcher(s).replaceAll(" ");
        s = BLANK_LINES.matcher(s).replaceAll("\n\n");
        return s.strip();
    }

    private static String checked(String text, int min, int max, String what) {
        String s = clean(text);
        if (s.length() < min) {
            throw new OrderRuleViolation(what + " es muy corta: escribe al menos " + min + " caracteres.");
        }
        if (s.length() > max) {
            throw new OrderRuleViolation(what + " puede tener hasta " + max + " caracteres.");
        }
        if (hasContactData(s)) {
            throw new OrderRuleViolation(CONTACT_MESSAGE);
        }
        return s;
    }
}
