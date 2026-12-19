package com.essenza.draco.modules.sales.infrastructure.inbound.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.AnswerRequest;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PageDto;
import com.essenza.draco.modules.sales.application.dto.storefront.StorefrontDtos.PanelQuestionDto;
import com.essenza.draco.modules.sales.application.input.storefront.AnswerStorefrontQuestionUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.HideStorefrontQuestionUseCase;
import com.essenza.draco.modules.sales.application.input.storefront.SearchQuestionInboxUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/** Bandeja del panel para responder u ocultar las preguntas de la tienda en línea (VENTAS.VER / VENTAS.GESTIONAR). */
@RestController
@RequestMapping("/sales/storefront/questions")
@Tag(name = "Storefront questions", description = "Preguntas de los compradores sobre los productos de la tienda")
public class StorefrontQuestionPanelController {

    private final SearchQuestionInboxUseCase questionInbox;
    private final AnswerStorefrontQuestionUseCase answerQuestion;
    private final HideStorefrontQuestionUseCase hideQuestion;

    public StorefrontQuestionPanelController(SearchQuestionInboxUseCase questionInbox,
                                             AnswerStorefrontQuestionUseCase answerQuestion,
                                             HideStorefrontQuestionUseCase hideQuestion) {
        this.questionInbox = questionInbox;
        this.answerQuestion = answerQuestion;
        this.hideQuestion = hideQuestion;
    }

    @Operation(summary = "Bandeja", description = "PENDING (por defecto, las más antiguas primero), ANSWERED o HIDDEN.")
    @GetMapping
    public PageDto<PanelQuestionDto> inbox(@RequestParam(required = false) String status, @RequestParam(defaultValue = "0") int page) {
        return questionInbox.inbox(status, page);
    }

    @Operation(summary = "Responder", description = "Publica la respuesta (sin datos de contacto). Sirve también para corregirla.")
    @PostMapping("/{id}/answer")
    public PanelQuestionDto answer(@PathVariable long id, @RequestBody AnswerRequest request) {
        return answerQuestion.answer(id, request == null ? null : request.answer());
    }

    @Operation(summary = "Ocultar", description = "Deja de publicar la pregunta (spam, ofensiva o que no es del producto).")
    @PostMapping("/{id}/hide")
    public ResponseEntity<Void> hide(@PathVariable long id) {
        hideQuestion.hide(id);
        return ResponseEntity.noContent().build();
    }
}
