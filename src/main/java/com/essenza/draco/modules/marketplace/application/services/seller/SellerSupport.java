package com.essenza.draco.modules.marketplace.application.services.seller;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Component;

import com.essenza.draco.modules.marketplace.application.MarketplacePermissions;
import com.essenza.draco.modules.marketplace.domain.dto.SellerDtos.ContactDto;
import com.essenza.draco.modules.marketplace.domain.dto.SellerDtos.ReadinessDto;
import com.essenza.draco.modules.marketplace.domain.dto.SellerDtos.SaveSellerRequest;
import com.essenza.draco.modules.marketplace.domain.dto.SellerDtos.SellerDetailDto;
import com.essenza.draco.modules.marketplace.domain.dto.SellerDtos.SellerSummaryDto;
import com.essenza.draco.modules.marketplace.application.output.repository.AssignmentStore;
import com.essenza.draco.modules.marketplace.application.output.repository.AssignmentStore.AssignmentRow;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore.DocumentRow;
import com.essenza.draco.modules.marketplace.application.output.repository.SellerStore.SellerRow;
import com.essenza.draco.modules.marketplace.application.services.assignment.AssignmentSupport;
import com.essenza.draco.modules.marketplace.application.services.seller_document.SellerDocumentSupport;
import com.essenza.draco.modules.marketplace.domain.MarketplaceRuleViolation;
import com.essenza.draco.modules.marketplace.domain.assignment.PlanSchedule;
import com.essenza.draco.modules.marketplace.domain.assignment.PlanSchedule.State;
import com.essenza.draco.modules.marketplace.domain.plan.PlanEnums;
import com.essenza.draco.modules.marketplace.domain.seller.SellerEnums.Action;
import com.essenza.draco.modules.marketplace.domain.seller.SellerEnums.DocType;
import com.essenza.draco.modules.marketplace.domain.seller.SellerEnums.Kind;
import com.essenza.draco.modules.marketplace.domain.seller.SellerEnums.Status;
import com.essenza.draco.modules.marketplace.domain.seller.SellerProfile;
import com.essenza.draco.modules.marketplace.domain.seller.SellerProfile.SellerContact;
import com.essenza.draco.modules.marketplace.domain.seller.SellerWorkflow;
import com.essenza.draco.modules.marketplace.domain.seller.SellerWorkflow.DocumentState;
import com.essenza.draco.modules.marketplace.domain.seller.SellerWorkflow.Readiness;
import com.essenza.draco.shared.exceptions.ConflictException;
import com.essenza.draco.shared.exceptions.NotFoundException;
import com.essenza.draco.shared.security.ActorProvider;
import com.essenza.draco.shared.security.RequestActor;

/** Lógica compartida de la ficha del vendedor: carga, readiness, detalle y control de versión. */
@Component
public class SellerSupport {

    private final SellerStore sellers;
    private final AssignmentStore assignments;
    private final Clock clock;

    public SellerSupport(SellerStore sellers, AssignmentStore assignments, Clock marketplaceClock) {
        this.sellers = sellers;
        this.assignments = assignments;
        this.clock = marketplaceClock;
    }

    public static String permissionFor(Action action) {
        return action == Action.SUBMIT ? MarketplacePermissions.SELLERS_MANAGE : MarketplacePermissions.SELLERS_APPROVE;
    }

    public SellerRow load(RequestActor actor, long id, boolean forUpdate) {
        return sellers.find(actor.companyId(), id, forUpdate)
                .orElseThrow(() -> new NotFoundException("Vendedor " + id + " no encontrado."));
    }

    public Readiness readiness(RequestActor actor, SellerRow row) {
        List<DocumentState> docs = sellers.documents(actor.companyId(), row.id(), false).stream()
                .map(d -> new DocumentState(d.kind(), d.review())).toList();
        LocalDate today = today();
        boolean hasPlan = assignments.bySeller(actor.companyId(), row.id()).stream()
                .map(a -> period(a).stateOn(today))
                .anyMatch(state -> state == State.CURRENT || state == State.SCHEDULED);
        return SellerWorkflow.readiness(row.profile(), docs, hasPlan);
    }

    public SellerDetailDto detail(RequestActor actor, SellerRow row) {
        SellerProfile p = row.profile();
        Readiness readiness = readiness(actor, row);
        List<String> allowed = SellerWorkflow.actionsFrom(row.status()).stream()
                .filter(a -> actor.has(permissionFor(a))).map(Enum::name).toList();
        List<DocumentRow> docs = sellers.documents(actor.companyId(), row.id(), true);
        LocalDate today = today();
        return new SellerDetailDto(row.id(), p.code(), p.kind().name(), p.legalName(), p.tradeName(), p.docType().name(),
                p.docNumber(), p.email(), p.phone(), p.website(), p.address(), p.city(), p.description(),
                p.accountManagerId(), p.accountManagerName(),
                p.contacts().stream().map(c -> new ContactDto(c.name(), c.role(), c.email(), c.phone(), c.primary())).toList(),
                row.status().name(), row.statusReason(), row.statusChangedAt(), row.approvedAt(), row.approvedBy(),
                row.version(), new ReadinessDto(readiness.forSubmit(), readiness.forApproval()), allowed,
                SellerWorkflow.requiredDocuments(p.kind(), p.docType()).stream().map(Enum::name).sorted().toList(),
                docs.stream().map(SellerDocumentSupport::toDto).toList(),
                assignments.bySeller(actor.companyId(), row.id()).stream().map(a -> AssignmentSupport.toDto(a, today)).toList(),
                row.createdAt(), row.createdBy(), row.updatedAt(), row.updatedBy());
    }

    public static PlanSchedule.Period period(AssignmentRow a) {
        return new PlanSchedule.Period(a.id(), a.startsOn(), a.endsOn(), a.cancelledAt() != null);
    }

    public static SellerSummaryDto summary(SellerRow row, List<AssignmentRow> open, LocalDate today) {
        AssignmentRow current = open.stream().filter(a -> period(a).stateOn(today) == State.CURRENT).findFirst().orElse(null);
        AssignmentRow scheduled = open.stream().filter(a -> period(a).stateOn(today) == State.SCHEDULED).findFirst().orElse(null);
        SellerProfile p = row.profile();
        return new SellerSummaryDto(row.id(), p.code(), p.kind().name(), p.legalName(), p.tradeName(), p.docType().name(),
                p.docNumber(), p.email(), p.phone(), p.city(), row.status().name(), p.accountManagerName(),
                current == null ? null : current.planCode(), current == null ? null : current.planName(),
                current == null ? null : current.planVersion(), scheduled == null ? null : scheduled.startsOn(),
                row.createdAt(), row.updatedAt());
    }

    public static SellerProfile profile(SaveSellerRequest r, SellerProfile previous) {
        List<SellerContact> contacts = new ArrayList<>();
        if (r.contacts() != null) {
            for (ContactDto c : r.contacts()) {
                if (c == null) {
                    continue;
                }
                contacts.add(new SellerContact(c.name(), c.role(), c.email(), c.phone(), c.primary()));
            }
        }
        String code = r.code();
        if (previous != null) {
            String requested = SellerProfile.normalizeCode(code);
            MarketplaceRuleViolation.check(requested == null || requested.equals(previous.code()),
                    "El código del vendedor no se cambia.");
            code = previous.code();
        }
        // El id del responsable nunca se toma del navegador: solo el servidor lo fija (el actor al
        // crear) y se conserva mientras no cambie el nombre; un nombre nuevo queda como texto.
        String managerName = r.accountManagerName() == null || r.accountManagerName().isBlank() ? null : r.accountManagerName().trim();
        String managerId = previous != null && managerName != null && managerName.equals(previous.accountManagerName())
                ? previous.accountManagerId() : null;
        return new SellerProfile(code, PlanEnums.parse(Kind.class, r.kind(), "El tipo de vendedor"), r.legalName(),
                r.tradeName(), PlanEnums.parse(DocType.class, r.docType(), "El tipo de documento"), r.docNumber(),
                r.email(), r.phone(), r.website(), r.address(), r.city(), r.description(), managerId, managerName, contacts);
    }

    public static SellerProfile withManager(SellerProfile p, String id, String name) {
        return new SellerProfile(p.code(), p.kind(), p.legalName(), p.tradeName(), p.docType(), p.docNumber(), p.email(),
                p.phone(), p.website(), p.address(), p.city(), p.description(), id, name, p.contacts());
    }

    /** Resumen de campos cambiados para la auditoría (sin valores sensibles). */
    public static String changes(SellerProfile before, SellerProfile after) {
        List<String> changed = new ArrayList<>();
        if (!Objects.equals(before.legalName(), after.legalName())) changed.add("legal_name");
        if (!Objects.equals(before.tradeName(), after.tradeName())) changed.add("trade_name");
        if (before.docType() != after.docType() || !Objects.equals(before.docNumber(), after.docNumber())) changed.add("document");
        if (!Objects.equals(before.email(), after.email())) changed.add("email");
        if (!Objects.equals(before.phone(), after.phone())) changed.add("phone");
        if (!Objects.equals(before.address(), after.address()) || !Objects.equals(before.city(), after.city())) changed.add("address");
        if (!Objects.equals(before.website(), after.website())) changed.add("website");
        if (!Objects.equals(before.description(), after.description())) changed.add("description");
        if (!Objects.equals(before.accountManagerId(), after.accountManagerId())
                || !Objects.equals(before.accountManagerName(), after.accountManagerName())) changed.add("account_manager");
        if (!Objects.equals(before.contacts(), after.contacts())) changed.add("contacts");
        if (before.kind() != after.kind()) changed.add("kind");
        return changed.isEmpty() ? "sin cambios" : String.join(",", changed);
    }

    public static void checkVersion(SellerRow row, Integer version) {
        MarketplaceRuleViolation.check(version != null, "Falta version (concurrencia).");
        if (row.version() != version) {
            throw stale();
        }
    }

    public static ConflictException stale() {
        return new ConflictException("El vendedor cambió mientras lo editabas. Recarga e intenta de nuevo.");
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    public Clock clock() {
        return clock;
    }
}
