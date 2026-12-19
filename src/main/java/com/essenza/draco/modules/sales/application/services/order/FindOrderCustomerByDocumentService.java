package com.essenza.draco.modules.sales.application.services.order;

import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.essenza.draco.modules.sales.application.dto.order.CustomerByDocumentDto;
import com.essenza.draco.modules.sales.application.dto.order.CustomerLookupDto;
import com.essenza.draco.modules.sales.application.input.order.FindOrderCustomerByDocumentUseCase;
import com.essenza.draco.modules.sales.application.output.gateway.PersonDirectory;
import com.essenza.draco.modules.sales.domain.model.order.OrderRuleViolation;

@Service
public class FindOrderCustomerByDocumentService implements FindOrderCustomerByDocumentUseCase {

    private final OrderInsightsSupport support;

    public FindOrderCustomerByDocumentService(OrderInsightsSupport support) {
        this.support = support;
    }

    /** Cliente por documento: usuario de la empresa en el registro central (access_control) más su última orden. */
    @Override
    @Transactional(readOnly = true)
    public CustomerByDocumentDto customerByDocument(String docType, String docNumber, Long companyId) {
        String number = docNumber == null ? "" : docNumber.trim().replace(" ", "").replace(".", "");
        if (number.length() < 3 || number.length() > 30) {
            throw new OrderRuleViolation("Escribe un número de documento válido (3 a 30 caracteres).");
        }
        String type = docType == null || docType.isBlank() ? null : docType.trim().toUpperCase(Locale.ROOT);
        PersonDirectory.Result central = support.directory.findByDocument(companyId, OrderInsightsSupport.centralDocType(type), number);
        CustomerLookupDto last = support.insights.latestByDocument(number).orElse(null);
        PersonDirectory.Person person = central.person();
        String centralType = person == null ? null : OrderInsightsSupport.storeDocType(person.typeId());
        boolean typeMatches = person == null || type == null || centralType == null || centralType.equals(type);
        String username = person == null ? null : person.username();
        String email = username != null && OrderInsightsSupport.EMAIL.matcher(username).matches() ? username.toLowerCase(Locale.ROOT)
                : last == null ? null : last.email();
        String source = person != null ? "CENTRAL" : last != null ? "ORDERS" : "NONE";
        return new CustomerByDocumentDto(source, central.status().name(), typeMatches,
                person != null ? person.clientId() : last == null ? null : last.customerId(),
                person != null && centralType != null ? centralType : last != null && last.docType() != null ? last.docType() : type,
                person != null && person.cardId() != null ? person.cardId() : number,
                person != null && person.fullName() != null ? person.fullName() : last == null ? null : last.name(),
                person != null ? ("NIT".equals(centralType) ? "COMPANY" : "PERSON") : last == null ? null : last.kind(),
                person == null ? null : person.status(), person == null ? null : person.userId(), username,
                person == null ? null : person.userStatus(), email,
                last == null ? null : last.phone(), last == null ? null : last.billingAddress(),
                last == null ? null : last.billingCity(), last == null ? null : last.recipientName(),
                last == null ? null : last.recipientPhone(), last == null ? null : last.shipAddress(),
                last == null ? null : last.shipAddressDetail(), last == null ? null : last.shipCountryId(),
                last == null ? null : last.shipStateId(), last == null ? null : last.shipCityId(),
                last == null ? null : last.shipCity(), last == null ? null : last.shipPostalCode(),
                last == null ? 0 : last.ordersCount(), last == null ? null : last.lastOrderAt());
    }
}
