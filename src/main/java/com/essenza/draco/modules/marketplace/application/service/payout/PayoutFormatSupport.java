package com.essenza.draco.modules.marketplace.application.service.payout;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BankDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.ColumnDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.FormatDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.LayoutDto;
import com.essenza.draco.modules.marketplace.application.port.PayoutStore;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutFileLayout;
import com.essenza.draco.modules.marketplace.domain.payout.PayoutRules;

/** Conversiones compartidas del formato del archivo de pagos y del catálogo de entidades. */
public final class PayoutFormatSupport {

    static final com.fasterxml.jackson.databind.ObjectMapper JSON = new com.fasterxml.jackson.databind.ObjectMapper();
    static final Set<String> EXTENSIONS = Set.of("csv", "txt", "prn", "dat");
    static final Set<String> ENCODINGS = Set.of("UTF-8", "ISO-8859-1", "windows-1252");

    private PayoutFormatSupport() {
    }

    public static FormatDto genericFormat() {
        return new FormatDto(0L, "Genérico (CSV)", "csv", "UTF-8", true, true, layoutDto(PayoutFileLayout.generic()), null, null);
    }

    public static FormatDto formatDto(PayoutStore.FormatRow f) {
        LayoutDto layout;
        try {
            layout = JSON.readValue(f.layoutJson(), LayoutDto.class);
        } catch (Exception ex) {
            throw new IllegalStateException("El formato " + f.id() + " tiene un diseño ilegible.", ex);
        }
        return new FormatDto(f.id(), f.name(), f.extension(), f.encoding(), f.active(), false, layout, f.updatedByName(), f.updatedAt());
    }

    public static String json(LayoutDto layout) {
        try {
            return JSON.writeValueAsString(layout);
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo guardar el diseño del formato.", ex);
        }
    }

    public static PayoutFileLayout.Layout toLayout(LayoutDto d) {
        MarketplaceRuleViolation.check(d != null, "Falta el diseño del archivo.");
        PayoutFileLayout.FileType type = parse(PayoutFileLayout.FileType.class, d.type(), "El tipo de archivo");
        String delimiter = d.delimiter() == null ? "," : "TAB".equalsIgnoreCase(d.delimiter()) || "\\t".equals(d.delimiter()) ? "\t" : d.delimiter();
        String lineEnding = "LF".equalsIgnoreCase(d.lineEnding()) ? "\n" : "\r\n";
        return new PayoutFileLayout.Layout(type, delimiter, Boolean.TRUE.equals(d.titleRow()), lineEnding,
                d.amountDecimals() == null ? 2 : d.amountDecimals(), d.amountSeparator() == null ? "." : d.amountSeparator(),
                blank(d.datePattern()) == null ? "yyyyMMdd" : d.datePattern().trim(), Boolean.TRUE.equals(d.asciiOnly()),
                codes(d.accountTypeCodes()), codes(d.keyTypeCodes()), codes(d.docTypeCodes()), columns(d.header()), columns(d.detail()),
                columns(d.footer()));
    }

    private static java.util.Map<String, String> codes(java.util.Map<String, String> map) {
        java.util.Map<String, String> result = new java.util.HashMap<>();
        if (map != null) {
            map.forEach((k, v) -> {
                if (k != null && v != null && !k.isBlank()) {
                    MarketplaceRuleViolation.check(v.length() <= 20, "Los códigos tienen máximo 20 caracteres.");
                    result.put(k.trim().toUpperCase(Locale.ROOT), v.trim());
                }
            });
        }
        return result;
    }

    private static List<PayoutFileLayout.Column> columns(List<ColumnDto> list) {
        if (list == null) {
            return List.of();
        }
        MarketplaceRuleViolation.check(list.size() <= 60, "Máximo 60 columnas por registro.");
        return list.stream().map(c -> {
            MarketplaceRuleViolation.check(c != null, "Hay una columna vacía.");
            return new PayoutFileLayout.Column(parse(PayoutFileLayout.Field.class, c.field(), "El dato de la columna"),
                    c.title() == null ? null : c.title().trim(), c.width() == null ? 0 : c.width(),
                    c.align() == null ? PayoutFileLayout.Align.LEFT : parse(PayoutFileLayout.Align.class, c.align(), "La alineación"),
                    c.pad() == null || c.pad().isEmpty() ? ' ' : c.pad().charAt(0), c.value());
        }).toList();
    }

    static LayoutDto layoutDto(PayoutFileLayout.Layout l) {
        java.util.function.Function<List<PayoutFileLayout.Column>, List<ColumnDto>> cols = list -> list.stream()
                .map(c -> new ColumnDto(c.field().name(), c.title(), c.width(), c.align().name(), String.valueOf(c.pad()), c.value())).toList();
        return new LayoutDto(l.type().name(), "\t".equals(l.delimiter()) ? "TAB" : l.delimiter(), l.titleRow(),
                "\n".equals(l.lineEnding()) ? "LF" : "CRLF", l.amountDecimals(), l.amountSeparator(), l.datePattern(), l.asciiOnly(),
                l.accountTypeCodes(), l.keyTypeCodes(), l.docTypeCodes(), cols.apply(l.header()), cols.apply(l.detail()),
                cols.apply(l.footer()));
    }

    private static <E extends Enum<E>> E parse(Class<E> type, String value, String label) {
        try {
            return Enum.valueOf(type, value == null ? "" : value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new MarketplaceRuleViolation(label + " no es válido: " + value + ".");
        }
    }

    /** Vacío = quitarlo. */
    public static String providerBankId(String value) {
        String v = blank(value);
        MarketplaceRuleViolation.check(v == null || v.matches("[A-Za-z0-9-]{1,40}"),
                "El id de la entidad en el proveedor solo lleva letras, números y guiones (máximo 40).");
        return v;
    }

    public static BankDto bankDto(PayoutStore.BankRow b) {
        return new BankDto(b.id(), b.code(), b.name(), b.kind(), b.achCode(), b.active(), b.position(),
                PayoutRules.accountTypesFor(b.kind()).stream().sorted().toList(), b.wompiBankId());
    }

    public static String codeOf(String name) {
        String plain = java.text.Normalizer.normalize(name, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        String code = plain.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]+", "_").replaceAll("^_+|_+$", "");
        return code.length() > 40 ? code.substring(0, 40) : code;
    }

    public static String upper(String value) {
        return blank(value) == null ? null : value.trim().toUpperCase(Locale.ROOT);
    }

    public static String blank(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
