package com.essenza.draco.modules.product_details.application.services.unit;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.product_details.application.dto.unit.SaveUnitDto;
import com.essenza.draco.modules.product_details.application.dto.unit.UnitDto;
import com.essenza.draco.modules.product_details.application.output.repository.UnitRepository;
import com.essenza.draco.modules.product_details.domain.model.unit.UnitDimension;
import com.essenza.draco.modules.product_details.domain.model.unit.UnitOfMeasure;
import com.essenza.draco.modules.product_details.domain.model.unit.UnitRuleViolation;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;

/**
 * Reglas compartidas del catálogo de unidades:
 * <ul>
 *   <li>Código y nombre únicos (entre no borradas).</li>
 *   <li>Cada magnitud (salvo OTHER) tiene una unidad base con factor 1; elegir otra base
 *       reescala los factores de la magnitud.</li>
 *   <li>No se cambia la magnitud ni se borra una unidad en uso; la base no se borra mientras
 *       queden otras unidades en su magnitud.</li>
 * </ul>
 */
@Service
public class UnitSupport {

    static final MathContext PRECISION = new MathContext(24, RoundingMode.HALF_UP);
    static final Comparator<UnitOfMeasure> ORDER = Comparator
            .comparing((UnitOfMeasure u) -> u.getDimension().ordinal())
            .thenComparing(UnitOfMeasure::getFactor)
            .thenComparing(UnitOfMeasure::getName);

    final UnitRepository units;

    public UnitSupport(UnitRepository units) {
        this.units = units;
    }

    /**
     * {@code unit} pasa a ser la base: todos los factores de su magnitud se dividen por
     * su factor actual, de modo que ella queda en 1 y las conversiones no cambian.
     */
    void promoteToBase(UnitOfMeasure unit) {
        BigDecimal pivot = unit.getFactor();
        for (UnitOfMeasure other : siblings(unit.getDimension(), unit.getId())) {
            units.save(other.rescaled(other.getFactor().divide(pivot, PRECISION), false));
        }
        units.save(unit.rescaled(BigDecimal.ONE, true));
    }

    List<UnitOfMeasure> siblings(UnitDimension dimension, Long excludeId) {
        return units.findAll().stream()
                .filter(u -> u.getDimension() == dimension && !u.getId().equals(excludeId))
                .toList();
    }

    void checkUnique(String code, String name, Long excludeId) {
        if (units.codeTaken(code, excludeId)) {
            throw new ConflictException("Ya existe una unidad con el código " + code + ".");
        }
        if (name != null && units.nameTaken(name.trim(), excludeId)) {
            throw new ConflictException("Ya existe una unidad llamada " + name.trim() + ".");
        }
    }

    static BigDecimal requireFactor(BigDecimal factor) {
        if (factor == null || factor.signum() <= 0) {
            throw new UnitRuleViolation("Indica el factor: cuántas unidades base de la magnitud equivale esta unidad.");
        }
        return factor;
    }

    static int decimalsOf(SaveUnitDto input, UnitDimension dimension) {
        return decimalsOf(input, dimension, dimension == UnitDimension.COUNT ? 0 : 2);
    }

    static int decimalsOf(SaveUnitDto input, UnitDimension dimension, int fallback) {
        return input.decimals() != null ? input.decimals() : fallback;
    }

    UnitOfMeasure require(Long id) {
        return units.findById(id).orElseThrow(() -> new NotFoundException("Unidad no encontrada: " + id));
    }

    UnitOfMeasure resolve(String ref) {
        if (ref == null || ref.isBlank()) {
            throw new UnitRuleViolation("Indica las unidades de origen y destino.");
        }
        String value = ref.trim();
        Optional<UnitOfMeasure> found = value.matches("\\d{1,18}")
                ? units.findById(Long.valueOf(value))
                : units.findByCode(value.toLowerCase(Locale.ROOT));
        return found.orElseThrow(() -> new NotFoundException("Unidad no encontrada: " + value));
    }

    /** "Bulto x 25" → "bulto_x_25" (sin tildes, máx. 20). */
    static String deriveCode(String text) {
        String plain = Normalizer.normalize(text == null ? "" : text, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        String code = plain.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
        if (code.isEmpty()) {
            code = "unidad";
        }
        return code.length() > 20 ? code.substring(0, 20).replaceAll("_+$", "") : code;
    }

    static UnitDto toDto(UnitOfMeasure unit, List<UnitOfMeasure> all, Map<Long, Long> usage) {
        String baseSymbol = unit.getDimension() == UnitDimension.OTHER ? null : all.stream()
                .filter(u -> u.getDimension() == unit.getDimension() && u.isBase())
                .map(UnitOfMeasure::getSymbol).findFirst().orElse(null);
        return new UnitDto(unit.getId(), unit.getCode(), unit.getSymbol(), unit.getName(), unit.getDimension().name(),
                unit.getFactor(), unit.isBase(), baseSymbol, unit.getDecimals(), unit.isActive(),
                usage.getOrDefault(unit.getId(), 0L));
    }
}
