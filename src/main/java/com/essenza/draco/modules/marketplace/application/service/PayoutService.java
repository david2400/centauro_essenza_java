package com.essenza.draco.modules.marketplace.application.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BankAccountDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BankDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BatchDetailDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.BatchSummaryDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.CreateBatchRequest;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.ExportFile;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.FormatDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.FormatPreviewDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.LayoutDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.PayRequest;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.PreviewDto;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.ReasonRequest;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.SaveBankAccountRequest;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.SaveBankRequest;
import com.essenza.draco.modules.marketplace.application.dto.PayoutDtos.SaveFormatRequest;
import com.essenza.draco.modules.marketplace.application.port.PayoutDispatcher;
import com.essenza.draco.modules.marketplace.application.port.PayoutStore;
import com.essenza.draco.modules.marketplace.application.port.SellerLedgerStore;
import com.essenza.draco.modules.marketplace.application.service.payout.CancelPayoutBatchService;
import com.essenza.draco.modules.marketplace.application.service.payout.CreateBankService;
import com.essenza.draco.modules.marketplace.application.service.payout.CreatePayoutBatchService;
import com.essenza.draco.modules.marketplace.application.service.payout.ExportPayoutCsvService;
import com.essenza.draco.modules.marketplace.application.service.payout.ExportPayoutFileService;
import com.essenza.draco.modules.marketplace.application.service.payout.GetPayoutBatchService;
import com.essenza.draco.modules.marketplace.application.service.payout.GetSellerBankAccountService;
import com.essenza.draco.modules.marketplace.application.service.payout.ListBanksService;
import com.essenza.draco.modules.marketplace.application.service.payout.ListPayoutDispatchProblemsService;
import com.essenza.draco.modules.marketplace.application.service.payout.ListPayoutFormatsService;
import com.essenza.draco.modules.marketplace.application.service.payout.PayAllPayoutItemsService;
import com.essenza.draco.modules.marketplace.application.service.payout.PayPayoutItemService;
import com.essenza.draco.modules.marketplace.application.service.payout.PayoutSupport;
import com.essenza.draco.modules.marketplace.application.service.payout.PreviewPayoutFormatService;
import com.essenza.draco.modules.marketplace.application.service.payout.PreviewPayoutsService;
import com.essenza.draco.modules.marketplace.application.service.payout.RejectPayoutItemService;
import com.essenza.draco.modules.marketplace.application.service.payout.SavePayoutFormatService;
import com.essenza.draco.modules.marketplace.application.service.payout.SaveSellerBankAccountService;
import com.essenza.draco.modules.marketplace.application.service.payout.SearchPayoutBatchesService;
import com.essenza.draco.modules.marketplace.application.service.payout.UpdateBankService;
import com.essenza.draco.shared.security.ActorProvider;

/**
 * Fachada de las liquidaciones a vendedores: delega cada operación en su servicio especializado.
 * Los constructores crudos componen los servicios internamente para las pruebas de integración;
 * en producción Spring inyecta los servicios por operación, que llevan las anotaciones transaccionales.
 */
@Service
public class PayoutService {

    private final PreviewPayoutsService previewService;
    private final CreatePayoutBatchService createService;
    private final PayPayoutItemService payService;
    private final PayAllPayoutItemsService payAllService;
    private final RejectPayoutItemService rejectService;
    private final CancelPayoutBatchService cancelService;
    private final GetPayoutBatchService getService;
    private final SearchPayoutBatchesService searchService;
    private final ExportPayoutCsvService exportCsvService;
    private final ExportPayoutFileService exportFileService;
    private final GetSellerBankAccountService bankAccountService;
    private final SaveSellerBankAccountService saveBankAccountService;
    private final ListPayoutFormatsService formatsService;
    private final SavePayoutFormatService saveFormatService;
    private final PreviewPayoutFormatService previewFormatService;
    private final ListBanksService banksService;
    private final CreateBankService createBankService;
    private final UpdateBankService updateBankService;
    private final ListPayoutDispatchProblemsService dispatchProblemsService;

    @Autowired
    public PayoutService(PreviewPayoutsService previewService, CreatePayoutBatchService createService,
                         PayPayoutItemService payService, PayAllPayoutItemsService payAllService,
                         RejectPayoutItemService rejectService, CancelPayoutBatchService cancelService,
                         GetPayoutBatchService getService, SearchPayoutBatchesService searchService,
                         ExportPayoutCsvService exportCsvService, ExportPayoutFileService exportFileService,
                         GetSellerBankAccountService bankAccountService, SaveSellerBankAccountService saveBankAccountService,
                         ListPayoutFormatsService formatsService, SavePayoutFormatService saveFormatService,
                         PreviewPayoutFormatService previewFormatService, ListBanksService banksService,
                         CreateBankService createBankService, UpdateBankService updateBankService,
                         ListPayoutDispatchProblemsService dispatchProblemsService) {
        this.previewService = previewService;
        this.createService = createService;
        this.payService = payService;
        this.payAllService = payAllService;
        this.rejectService = rejectService;
        this.cancelService = cancelService;
        this.getService = getService;
        this.searchService = searchService;
        this.exportCsvService = exportCsvService;
        this.exportFileService = exportFileService;
        this.bankAccountService = bankAccountService;
        this.saveBankAccountService = saveBankAccountService;
        this.formatsService = formatsService;
        this.saveFormatService = saveFormatService;
        this.previewFormatService = previewFormatService;
        this.banksService = banksService;
        this.createBankService = createBankService;
        this.updateBankService = updateBankService;
        this.dispatchProblemsService = dispatchProblemsService;
    }

    public PayoutService(PayoutStore store, SellerLedgerStore ledger, ActorProvider actors, Clock marketplaceClock, int holdDays) {
        this(store, ledger, actors, marketplaceClock, holdDays, null);
    }

    /** Constructor crudo para las pruebas de integración: compone los servicios sin transacciones. */
    public PayoutService(PayoutStore store, SellerLedgerStore ledger, ActorProvider actors, Clock marketplaceClock,
                         int holdDays, PayoutDispatcher dispatcher) {
        PayoutSupport support = new PayoutSupport(store, ledger, actors, marketplaceClock, Math.max(0, Math.min(holdDays, 90)),
                dispatcher, true);
        this.previewService = new PreviewPayoutsService(support);
        this.createService = new CreatePayoutBatchService(support, actors, marketplaceClock);
        this.payService = new PayPayoutItemService(support, actors);
        this.payAllService = new PayAllPayoutItemsService(support, actors);
        this.rejectService = new RejectPayoutItemService(support, actors, marketplaceClock);
        this.cancelService = new CancelPayoutBatchService(support, actors, marketplaceClock);
        this.getService = new GetPayoutBatchService(support);
        this.searchService = new SearchPayoutBatchesService(support);
        this.exportFileService = new ExportPayoutFileService(support, actors, marketplaceClock);
        this.exportCsvService = new ExportPayoutCsvService(this.exportFileService);
        this.bankAccountService = new GetSellerBankAccountService(support);
        this.saveBankAccountService = new SaveSellerBankAccountService(support, actors, marketplaceClock);
        this.formatsService = new ListPayoutFormatsService(support);
        this.saveFormatService = new SavePayoutFormatService(support, actors, marketplaceClock);
        this.previewFormatService = new PreviewPayoutFormatService(actors, marketplaceClock);
        this.banksService = new ListBanksService(support);
        this.createBankService = new CreateBankService(support, actors, marketplaceClock);
        this.updateBankService = new UpdateBankService(support, actors, marketplaceClock);
        this.dispatchProblemsService = new ListPayoutDispatchProblemsService(support);
    }

    public PreviewDto preview() {
        return previewService.preview();
    }

    public BatchDetailDto create(CreateBatchRequest request) {
        return createService.create(request);
    }

    public BatchDetailDto pay(long batchId, long itemId, PayRequest request) {
        return payService.pay(batchId, itemId, request);
    }

    public BatchDetailDto payAll(long batchId, PayRequest request) {
        return payAllService.payAll(batchId, request);
    }

    public BatchDetailDto reject(long batchId, long itemId, ReasonRequest request) {
        return rejectService.reject(batchId, itemId, request);
    }

    public BatchDetailDto cancel(long batchId, ReasonRequest request) {
        return cancelService.cancel(batchId, request);
    }

    public BatchDetailDto get(long batchId) {
        return getService.get(batchId);
    }

    public Page<BatchSummaryDto> search(String status, Pageable pageable) {
        return searchService.search(status, pageable);
    }

    public String exportCsv(long batchId) {
        return exportCsvService.exportCsv(batchId);
    }

    public ExportFile export(long batchId, Long formatId, LocalDate paymentDate) {
        return exportFileService.export(batchId, formatId, paymentDate);
    }

    public BankAccountDto bankAccount(long sellerId) {
        return bankAccountService.bankAccount(sellerId);
    }

    public BankAccountDto saveBankAccount(long sellerId, SaveBankAccountRequest request) {
        return saveBankAccountService.saveBankAccount(sellerId, request);
    }

    public List<FormatDto> formats(boolean includeInactive) {
        return formatsService.formats(includeInactive);
    }

    public FormatDto saveFormat(Long id, SaveFormatRequest request) {
        return saveFormatService.saveFormat(id, request);
    }

    public FormatPreviewDto previewFormat(LayoutDto layout) {
        return previewFormatService.previewFormat(layout);
    }

    public List<BankDto> banks(boolean includeInactive) {
        return banksService.banks(includeInactive);
    }

    public BankDto createBank(SaveBankRequest request) {
        return createBankService.createBank(request);
    }

    public BankDto updateBank(long id, SaveBankRequest request) {
        return updateBankService.updateBank(id, request);
    }

    public List<String> dispatchProblems(long batchId) {
        return dispatchProblemsService.dispatchProblems(batchId);
    }
}
