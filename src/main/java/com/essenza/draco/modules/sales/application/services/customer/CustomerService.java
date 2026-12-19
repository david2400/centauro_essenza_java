package com.essenza.draco.modules.sales.application.services.customer;

import java.time.Clock;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.sales.application.dto.customer.CustomerDtos.CustomerDetailDto;
import com.essenza.draco.modules.sales.application.dto.customer.CustomerDtos.CustomerLinkDto;
import com.essenza.draco.modules.sales.application.dto.customer.CustomerDtos.CustomerSummaryDto;
import com.essenza.draco.modules.sales.application.dto.customer.CustomerDtos.ImportResultDto;
import com.essenza.draco.modules.sales.application.dto.customer.CustomerDtos.SaveCustomerRequest;
import com.essenza.draco.modules.sales.application.input.customer.CreateCustomerUseCase;
import com.essenza.draco.modules.sales.application.input.customer.FindCustomerByDocumentUseCase;
import com.essenza.draco.modules.sales.application.input.customer.GetCustomerUseCase;
import com.essenza.draco.modules.sales.application.input.customer.ImportCustomersFromOrdersUseCase;
import com.essenza.draco.modules.sales.application.input.customer.SearchCustomersUseCase;
import com.essenza.draco.modules.sales.application.input.customer.UpdateCustomerUseCase;
import com.essenza.draco.modules.sales.application.output.repository.CustomerRegistry;
import com.essenza.draco.shared.security.ActorProvider;

/**
 * Fachada delegante de clientes: la lógica vive en los servicios por operación de este paquete
 * (las anotaciones transaccionales aplican ahí). Los constructores crudos existen para las pruebas
 * de integración que arman el servicio a mano; en producción Spring usa el constructor con los
 * servicios por operación.
 */
@Service
public class CustomerService {

    public static final String SALES_VIEW = CustomerSupport.SALES_VIEW;
    public static final String SALES_MANAGE = CustomerSupport.SALES_MANAGE;

    private final SearchCustomersUseCase searchCustomers;
    private final GetCustomerUseCase getCustomer;
    private final FindCustomerByDocumentUseCase findCustomerByDocument;
    private final CreateCustomerUseCase createCustomer;
    private final UpdateCustomerUseCase updateCustomer;
    private final ImportCustomersFromOrdersUseCase importFromOrders;

    @Autowired
    public CustomerService(SearchCustomersUseCase searchCustomers, GetCustomerUseCase getCustomer,
                           FindCustomerByDocumentUseCase findCustomerByDocument, CreateCustomerUseCase createCustomer,
                           UpdateCustomerUseCase updateCustomer, ImportCustomersFromOrdersUseCase importFromOrders) {
        this.searchCustomers = searchCustomers;
        this.getCustomer = getCustomer;
        this.findCustomerByDocument = findCustomerByDocument;
        this.createCustomer = createCustomer;
        this.updateCustomer = updateCustomer;
        this.importFromOrders = importFromOrders;
    }

    /** Constructor crudo para las pruebas de integración que arman el servicio a mano. */
    public CustomerService(CustomerRegistry customers, ActorProvider actors, Clock clock) {
        CustomerSupport support = new CustomerSupport(customers, actors, clock);
        this.searchCustomers = new SearchCustomersService(support);
        this.getCustomer = new GetCustomerService(support);
        this.findCustomerByDocument = new FindCustomerByDocumentService(support);
        this.createCustomer = new CreateCustomerService(support);
        this.updateCustomer = new UpdateCustomerService(support);
        this.importFromOrders = new ImportCustomersFromOrdersService(support);
    }

    /** Constructor crudo con el reloj del sistema. */
    public CustomerService(CustomerRegistry customers, ActorProvider actors) {
        this(customers, actors, Clock.system(CustomerSupport.ZONE));
    }

    public Page<CustomerSummaryDto> search(String q, Pageable pageable) {
        return searchCustomers.search(q, pageable);
    }

    public CustomerDetailDto get(long id) {
        return getCustomer.get(id);
    }

    public CustomerLinkDto findByDocument(String docType, String docNumber) {
        return findCustomerByDocument.findByDocument(docType, docNumber);
    }

    public CustomerDetailDto create(SaveCustomerRequest request) {
        return createCustomer.create(request);
    }

    public CustomerDetailDto update(long id, SaveCustomerRequest request) {
        return updateCustomer.update(id, request);
    }

    public ImportResultDto importFromOrders() {
        return importFromOrders.importFromOrders();
    }
}
