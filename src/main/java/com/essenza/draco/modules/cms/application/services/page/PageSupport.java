package com.essenza.draco.modules.cms.application.services.page;

import java.text.Normalizer;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.essenza.draco.modules.cms.application.output.repository.PageRepository;

/** Slugs de las páginas: derivación sin tildes y unicidad. */
@Service
public class PageSupport {

    final PageRepository repository;

    public PageSupport(PageRepository repository) {
        this.repository = repository;
    }

    void ensureSlugIsUnique(String slug, Long excludeId) {
        boolean exists = (excludeId == null)
                ? repository.existsBySlug(slug)
                : repository.existsBySlugExcludingId(slug, excludeId);

        if (exists) {
            throw new IllegalArgumentException("Slug already in use: " + slug);
        }
    }

    String resolveSlug(String slugCandidate, String fallbackTitle) {
        if (slugCandidate != null && !slugCandidate.isBlank()) {
            return slugify(slugCandidate);
        }
        if (fallbackTitle == null || fallbackTitle.isBlank()) {
            throw new IllegalArgumentException("Title or slug must be provided");
        }
        return slugify(fallbackTitle);
    }

    String slugify(String input) {
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("[\\p{InCombiningDiacriticalMarks}]", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\s-]", " ")
                .replaceAll("\\s+", "-")
                .replaceAll("-{2,}", "-")
                .replaceAll("^-|-$", "");

        if (normalized.isBlank()) {
            throw new IllegalArgumentException("Unable to generate slug from input");
        }

        return normalized;
    }
}
