package com.essenza.draco.modules.sales.application.services.storefront;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.ReviewRequest;
import com.essenza.draco.modules.sales.application.input.storefront.SubmitStoreReviewUseCase;
import com.essenza.draco.modules.sales.application.output.storefront.StorefrontReviewStore;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;

@Service
public class SubmitStoreReviewService implements SubmitStoreReviewUseCase {

    private final StorefrontSupport support;

    public SubmitStoreReviewService(StorefrontSupport support) {
        this.support = support;
    }

    /**
     * Calificar un producto comprado, desde el enlace privado del pedido. Una reseña por producto y comprador; entra
     * pendiente y se publica cuando el panel la aprueba.
     */
    @Override
    @Transactional
    public void review(String token, ReviewRequest request, String clientKey) {
        long company = support.company();
        if (!support.reviewLimiter.tryAcquire(clientKey, support.clock.instant())) {
            throw new ConflictException("Demasiadas reseñas seguidas. Inténtalo más tarde.");
        }
        long purchaseId = support.purchaseOf(token, company, clientKey);
        if (support.reviews == null) {
            throw new OrderRuleViolation("Las reseñas no están disponibles en este momento.");
        }
        if (request == null || request.productId() == null) {
            throw new OrderRuleViolation("Elige el producto que quieres calificar.");
        }
        int rating = request.rating() == null ? 0 : request.rating();
        if (rating < 1 || rating > 5) {
            throw new OrderRuleViolation("La calificación va de 1 a 5 estrellas.");
        }
        String comment = request.comment() == null ? "" : request.comment().strip();
        if (comment.length() < 10 || comment.length() > 2000) {
            throw new OrderRuleViolation("Cuéntanos tu experiencia en al menos 10 caracteres (máximo 2000).");
        }
        String title = StorefrontSupport.blankToNull(request.title() == null ? null : request.title().strip());
        if (title != null && title.length() > 120) {
            throw new OrderRuleViolation("El título puede tener hasta 120 caracteres.");
        }
        if (!support.paidPurchase(company, purchaseId)) {
            throw new OrderRuleViolation("Podrás calificar tus productos cuando recibas tu pedido.");
        }
        if (!support.reviews.purchasedProducts(purchaseId).containsKey(request.productId())) {
            throw new NotFoundException("Ese producto no está en tu pedido.");
        }
        StorefrontReviewStore.Buyer buyer = support.reviews.buyer(purchaseId)
                .orElseThrow(() -> new OrderRuleViolation("No encontramos los datos del comprador de este pedido."));
        if (support.reviews.reviewedBy(buyer.email(), List.of(request.productId())).contains(request.productId())) {
            throw new ConflictException("Ya calificaste este producto. Gracias por tu opinión.");
        }
        support.reviews.insert(request.productId(), buyer, rating, title, comment, support.clock.instant());
    }
}
