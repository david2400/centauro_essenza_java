package com.essenza.draco.modules.promotions.infrastructure.outbound.repositories.promotion;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.promotions.application.output.repository.PromotionStore;
import com.essenza.draco.modules.promotions.domain.model.Promotion;
import com.essenza.draco.modules.promotions.infrastructure.outbound.persistence.mysql.shop.PromotionEntity;
import com.essenza.draco.modules.promotions.infrastructure.outbound.persistence.mysql.shop.PromotionItemEntity;
import com.essenza.draco.shared.common.promotions.Promotions;

import jakarta.persistence.EntityManager;

/** Promociones: el panel las administra ({@link PromotionStore}) y Ventas lee las vigentes ({@link Promotions}). */
@Repository
public class PromotionsAdapter implements PromotionStore, Promotions {

    /** Tope de promociones vigentes que se cargan a la vez. */
    static final int MAX_ACTIVE = 200;

    private final EntityManager em;

    public PromotionsAdapter(EntityManager em) {
        this.em = em;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PromotionRule> active(long companyId, LocalDateTime now) {
        List<PromotionEntity> found = em.createQuery("select p from PromotionEntity p where p.companyId = :company"
                        + " and p.active = true and p.deleted = false and p.startsAt <= :now and (p.endsAt is null or p.endsAt > :now)"
                        + " order by p.id", PromotionEntity.class)
                .setParameter("company", companyId).setParameter("now", now).setMaxResults(MAX_ACTIVE).getResultList();
        Map<Long, List<PromotionItemEntity>> items = items(found.stream().map(PromotionEntity::getId).toList());
        return found.stream().map(p -> rule(p, items.getOrDefault(p.getId(), List.of()))).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Promotion> list(long companyId) {
        List<PromotionEntity> found = em.createQuery("select p from PromotionEntity p where p.companyId = :company"
                        + " and p.deleted = false order by p.startsAt desc, p.id desc", PromotionEntity.class)
                .setParameter("company", companyId).setMaxResults(MAX_LIST).getResultList();
        Map<Long, List<PromotionItemEntity>> items = items(found.stream().map(PromotionEntity::getId).toList());
        return found.stream().map(p -> domain(p, items.getOrDefault(p.getId(), List.of()))).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Promotion> find(long companyId, long id) {
        return entity(companyId, id).map(p -> domain(p, items(List.of(p.getId())).getOrDefault(p.getId(), List.of())));
    }

    @Override
    @Transactional
    public long save(long companyId, Promotion promotion, String actor) {
        PromotionEntity entity;
        if (promotion.id() == null) {
            entity = new PromotionEntity();
            entity.setCompanyId(companyId);
            entity.setCreatedBy(actor);
        } else {
            entity = entity(companyId, promotion.id())
                    .orElseThrow(() -> new IllegalStateException("La promoción " + promotion.id() + " no existe."));
            entity.setUpdatedBy(actor);
        }
        entity.setName(promotion.name());
        entity.setDescription(promotion.description());
        entity.setType(promotion.type());
        entity.setDiscountType(promotion.discountType());
        entity.setDiscountValue(promotion.discountValue());
        entity.setBuyQuantity(promotion.buyQuantity());
        entity.setPayQuantity(promotion.payQuantity());
        entity.setMinQuantity(promotion.minQuantity());
        entity.setPackPrice(promotion.packPrice());
        entity.setCombinable(promotion.combinable());
        entity.setActive(promotion.active());
        entity.setStartsAt(promotion.startsAt());
        entity.setEndsAt(promotion.endsAt());
        if (entity.getId() == null) {
            em.persist(entity);
        }
        em.flush();
        long id = entity.getId();
        em.createQuery("delete from PromotionItemEntity i where i.promotionId = :id").setParameter("id", id).executeUpdate();
        promotion.productIds().forEach(product -> em.persist(new PromotionItemEntity(id, product, null, 1)));
        promotion.categoryIds().forEach(category -> em.persist(new PromotionItemEntity(id, null, category, 1)));
        promotion.packItems().forEach((product, units) -> em.persist(new PromotionItemEntity(id, product, null, units)));
        return id;
    }

    @Override
    @Transactional
    public boolean delete(long companyId, long id, String actor) {
        Optional<PromotionEntity> found = entity(companyId, id);
        found.ifPresent(entity -> {
            entity.setDeleted(true);
            entity.setActive(false);
            entity.setUpdatedBy(actor);
        });
        return found.isPresent();
    }

    private Optional<PromotionEntity> entity(long companyId, long id) {
        return em.createQuery("select p from PromotionEntity p where p.id = :id and p.companyId = :company and p.deleted = false",
                        PromotionEntity.class)
                .setParameter("id", id).setParameter("company", companyId).getResultStream().findFirst();
    }

    private Map<Long, List<PromotionItemEntity>> items(Collection<Long> promotionIds) {
        if (promotionIds.isEmpty()) {
            return Map.of();
        }
        return em.createQuery("select i from PromotionItemEntity i where i.promotionId in :ids order by i.id", PromotionItemEntity.class)
                .setParameter("ids", promotionIds).getResultList().stream()
                .collect(Collectors.groupingBy(PromotionItemEntity::getPromotionId, LinkedHashMap::new, Collectors.toList()));
    }

    static PromotionRule rule(PromotionEntity p, List<PromotionItemEntity> items) {
        boolean pack = PACK.equals(p.getType());
        Set<Long> products = pack ? Set.of() : items.stream().map(PromotionItemEntity::getProductId)
                .filter(id -> id != null).collect(Collectors.toSet());
        Set<Long> categories = pack ? Set.of() : items.stream().map(PromotionItemEntity::getCategoryId)
                .filter(id -> id != null).collect(Collectors.toSet());
        return new PromotionRule(p.getId(), p.getName(), p.getType(), p.getDiscountType(), p.getDiscountValue(), p.getBuyQuantity(),
                p.getPayQuantity(), p.getMinQuantity(), p.getPackPrice(), p.isCombinable(), p.getStartsAt(), p.getEndsAt(), products,
                categories, pack ? packItems(items) : Map.of());
    }

    static Promotion domain(PromotionEntity p, List<PromotionItemEntity> items) {
        boolean pack = PACK.equals(p.getType());
        List<Long> products = new ArrayList<>();
        List<Long> categories = new ArrayList<>();
        if (!pack) {
            items.forEach(i -> {
                if (i.getProductId() != null) {
                    products.add(i.getProductId());
                } else if (i.getCategoryId() != null) {
                    categories.add(i.getCategoryId());
                }
            });
        }
        return new Promotion(p.getId(), p.getName(), p.getDescription(), p.getType(), p.getDiscountType(), p.getDiscountValue(),
                p.getBuyQuantity(), p.getPayQuantity(), p.getMinQuantity(), p.getPackPrice(), p.isCombinable(), p.isActive(),
                p.getStartsAt(), p.getEndsAt(), products, categories, pack ? packItems(items) : Map.of());
    }

    private static Map<Long, Integer> packItems(List<PromotionItemEntity> items) {
        Map<Long, Integer> pack = new LinkedHashMap<>();
        items.stream().filter(i -> i.getProductId() != null)
                .forEach(i -> pack.merge(i.getProductId(), i.getQuantity(), Integer::sum));
        return pack;
    }
}
