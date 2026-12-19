package com.essenza.draco.modules.marketplace.application.service;

import java.time.Clock;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.AdjustmentRequest;
import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.DocumentDto;
import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.MovementDto;
import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.MovementFilter;
import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.OptionDto;
import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.SaveDocumentRequest;
import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.StockFilter;
import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.StockRowDto;
import com.essenza.draco.modules.marketplace.application.dto.ConsignmentDtos.StockStatsDto;
import com.essenza.draco.modules.marketplace.application.port.ConsignmentStore;
import com.essenza.draco.modules.marketplace.application.port.SellerLedgerStore;
import com.essenza.draco.modules.marketplace.application.service.consignment.AdjustConsignmentStockService;
import com.essenza.draco.modules.marketplace.application.service.consignment.CalculateConsignmentUnitDaysService;
import com.essenza.draco.modules.marketplace.application.service.consignment.ConsignmentSupport;
import com.essenza.draco.modules.marketplace.application.service.consignment.FindConsignmentAvailableService;
import com.essenza.draco.modules.marketplace.application.service.consignment.GetConsignmentDocumentService;
import com.essenza.draco.modules.marketplace.application.service.consignment.GetConsignmentStatsService;
import com.essenza.draco.modules.marketplace.application.service.consignment.ListConsignmentSellerOptionsService;
import com.essenza.draco.modules.marketplace.application.service.consignment.ListConsignmentWarehouseOptionsService;
import com.essenza.draco.modules.marketplace.application.service.consignment.ReceiveConsignmentReturnService;
import com.essenza.draco.modules.marketplace.application.service.consignment.RecordConsignmentSaleService;
import com.essenza.draco.modules.marketplace.application.service.consignment.ReverseConsignmentSaleService;
import com.essenza.draco.modules.marketplace.application.service.consignment.SaveConsignmentDocumentService;
import com.essenza.draco.modules.marketplace.application.service.consignment.SearchConsignmentDocumentsService;
import com.essenza.draco.modules.marketplace.application.service.consignment.SearchConsignmentMovementsService;
import com.essenza.draco.modules.marketplace.application.service.consignment.SearchConsignmentStockService;
import com.essenza.draco.shared.common.marketplace.ConsignmentReturns;
import com.essenza.draco.shared.security.ActorProvider;

/**
 * Fachada de la consignación: implementa el SPI compartido {@link ConsignmentReturns} (lo consume
 * devoluciones) y delega cada operación en su servicio especializado. Los constructores crudos
 * componen los servicios internamente para las pruebas de integración; en producción Spring inyecta
 * los servicios por operación, que llevan las anotaciones transaccionales.
 */
@Service
public class ConsignmentService implements ConsignmentReturns {

    private final SaveConsignmentDocumentService saveDocumentService;
    private final AdjustConsignmentStockService adjustService;
    private final FindConsignmentAvailableService availableService;
    private final RecordConsignmentSaleService saleService;
    private final ReverseConsignmentSaleService saleReverseService;
    private final ReceiveConsignmentReturnService returnService;
    private final CalculateConsignmentUnitDaysService unitDaysService;
    private final SearchConsignmentStockService stockService;
    private final GetConsignmentStatsService statsService;
    private final SearchConsignmentMovementsService movementsService;
    private final SearchConsignmentDocumentsService documentsService;
    private final GetConsignmentDocumentService documentService;
    private final ListConsignmentSellerOptionsService sellerOptionsService;
    private final ListConsignmentWarehouseOptionsService warehouseOptionsService;

    @Autowired
    public ConsignmentService(SaveConsignmentDocumentService saveDocumentService, AdjustConsignmentStockService adjustService,
                              FindConsignmentAvailableService availableService, RecordConsignmentSaleService saleService,
                              ReverseConsignmentSaleService saleReverseService, ReceiveConsignmentReturnService returnService,
                              CalculateConsignmentUnitDaysService unitDaysService, SearchConsignmentStockService stockService,
                              GetConsignmentStatsService statsService, SearchConsignmentMovementsService movementsService,
                              SearchConsignmentDocumentsService documentsService, GetConsignmentDocumentService documentService,
                              ListConsignmentSellerOptionsService sellerOptionsService,
                              ListConsignmentWarehouseOptionsService warehouseOptionsService) {
        this.saveDocumentService = saveDocumentService;
        this.adjustService = adjustService;
        this.availableService = availableService;
        this.saleService = saleService;
        this.saleReverseService = saleReverseService;
        this.returnService = returnService;
        this.unitDaysService = unitDaysService;
        this.stockService = stockService;
        this.statsService = statsService;
        this.movementsService = movementsService;
        this.documentsService = documentsService;
        this.documentService = documentService;
        this.sellerOptionsService = sellerOptionsService;
        this.warehouseOptionsService = warehouseOptionsService;
    }

    /** Para pruebas sin estado de cuenta. */
    public ConsignmentService(ConsignmentStore store, ActorProvider actors, Clock marketplaceClock) {
        this(store, actors, marketplaceClock, null);
    }

    /** Constructor crudo para las pruebas de integración: compone los servicios sin transacciones. */
    public ConsignmentService(ConsignmentStore store, ActorProvider actors, Clock marketplaceClock, SellerLedgerStore ledger) {
        ConsignmentSupport support = new ConsignmentSupport(store, actors, marketplaceClock, ledger);
        this.saveDocumentService = new SaveConsignmentDocumentService(support, actors, marketplaceClock);
        this.adjustService = new AdjustConsignmentStockService(support, actors, marketplaceClock);
        this.availableService = new FindConsignmentAvailableService(support);
        this.saleService = new RecordConsignmentSaleService(support, marketplaceClock);
        this.saleReverseService = new ReverseConsignmentSaleService(support, marketplaceClock);
        this.returnService = new ReceiveConsignmentReturnService(support, marketplaceClock);
        this.unitDaysService = new CalculateConsignmentUnitDaysService(support, marketplaceClock);
        this.stockService = new SearchConsignmentStockService(support, marketplaceClock);
        this.statsService = new GetConsignmentStatsService(support);
        this.movementsService = new SearchConsignmentMovementsService(support);
        this.documentsService = new SearchConsignmentDocumentsService(support);
        this.documentService = new GetConsignmentDocumentService(support);
        this.sellerOptionsService = new ListConsignmentSellerOptionsService(support);
        this.warehouseOptionsService = new ListConsignmentWarehouseOptionsService(support);
    }

    public DocumentDto saveDocument(SaveDocumentRequest request) {
        return saveDocumentService.saveDocument(request);
    }

    public DocumentDto adjust(AdjustmentRequest request) {
        return adjustService.adjust(request);
    }

    public int availableFor(long companyId, long sellerId, long skuId) {
        return availableService.availableFor(companyId, sellerId, skuId);
    }

    public void sold(long offerId, long orderId, long lineId, int quantity) {
        saleService.sold(offerId, orderId, lineId, quantity);
    }

    public void unsold(long offerId, long orderId, long lineId) {
        saleReverseService.unsold(offerId, orderId, lineId);
    }

    @Override
    public Set<Long> receiveReturn(Long orderId, Long returnCaseId, Long warehouseId, List<ReturnedLine> lines) {
        return returnService.receiveReturn(orderId, returnCaseId, warehouseId, lines);
    }

    public long unitDays(long companyId, long sellerId, java.time.LocalDate from, java.time.LocalDate to) {
        return unitDaysService.unitDays(companyId, sellerId, from, to);
    }

    public Page<StockRowDto> stock(StockFilter filter, Pageable pageable) {
        return stockService.stock(filter, pageable);
    }

    public StockStatsDto stats() {
        return statsService.stats();
    }

    public Page<MovementDto> movements(MovementFilter filter, Pageable pageable) {
        return movementsService.movements(filter, pageable);
    }

    public Page<DocumentDto> documents(Long sellerId, String kind, Pageable pageable) {
        return documentsService.documents(sellerId, kind, pageable);
    }

    public DocumentDto document(long id) {
        return documentService.document(id);
    }

    public List<OptionDto> sellerOptions() {
        return sellerOptionsService.sellerOptions();
    }

    public List<OptionDto> warehouseOptions() {
        return warehouseOptionsService.warehouseOptions();
    }
}
