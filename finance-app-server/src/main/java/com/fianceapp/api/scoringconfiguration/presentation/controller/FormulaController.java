package com.fianceapp.api.scoringconfiguration.presentation.controller;

import com.fianceapp.api.scoringconfiguration.application.model.CreateFormulaRequest;
import com.fianceapp.api.scoringconfiguration.application.model.FormulaResponse;
import com.fianceapp.api.scoringconfiguration.application.usecase.FormulaUseCase;
import com.fianceapp.api.scoringconfiguration.presentation.dto.CreateFormulaHttpRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/formulas")
@PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
public class FormulaController {
    private final FormulaUseCase formulas;

    public FormulaController(FormulaUseCase formulas) {
        this.formulas = formulas;
    }

    @PostMapping
    public ResponseEntity<FormulaResponse> create(@Valid @RequestBody CreateFormulaHttpRequest request) {
        FormulaResponse response = formulas.create(new CreateFormulaRequest(request.getCode(), request.getVersion(),
                request.getExpression(), request.getImplementationKey(), request.getInputSchema(), request.getDescription()));
        return ResponseEntity.created(URI.create("/api/formulas/" + response.getId())).body(response);
    }

    @GetMapping
    public ResponseEntity<List<FormulaResponse>> getAll(@RequestParam(name = "code", required = false) String code) {
        return ResponseEntity.ok(code == null ? formulas.getAll() : formulas.getByCode(code));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FormulaResponse> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(formulas.getById(id));
    }
}
