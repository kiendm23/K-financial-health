package com.fianceapp.api.scoringconfiguration.application.service;

import com.fianceapp.api.scoringconfiguration.application.exception.CriterionCodeAlreadyExistsException;
import com.fianceapp.api.scoringconfiguration.application.model.CreateCriterionRequest;
import com.fianceapp.api.scoringconfiguration.application.model.CriterionResponse;
import com.fianceapp.api.scoringconfiguration.application.repository.CriterionRepository;
import com.fianceapp.api.scoringconfiguration.application.usecase.CriterionUseCase;

import com.fianceapp.api.scoringconfiguration.domain.model.ActivationStatus;
import com.fianceapp.api.scoringconfiguration.domain.model.Criterion;

import java.util.List;
import java.util.Objects;

public class CriterionService implements CriterionUseCase {
    private final CriterionRepository criterionRepository;

    public CriterionService(CriterionRepository criterionRepository){
        this.criterionRepository = Objects.requireNonNull(

                criterionRepository, "CriterionRepository không được null"
        );
    }

    @Override
    public CriterionResponse create(CreateCriterionRequest request) {

        if (request == null){
            throw new IllegalArgumentException("Dữ liệu không được null");
        };

        Criterion criterion = new Criterion(
                request.getCode(),
                request.getName(),
                request.getStatus(),
                request.getDescription()
        );

        if (criterionRepository.existByCode(criterion.getCode())){
            throw new CriterionCodeAlreadyExistsException(criterion.getCode());
        }

        Criterion savedCriterion = criterionRepository.save(criterion);

        return new CriterionResponse(savedCriterion.getId(),
                savedCriterion.getCode(),
                savedCriterion.getName(),
                savedCriterion.getStatus(),
                savedCriterion.getDescription()
                ) ;
    }

    @Override
    public List<CriterionResponse> getCriteria(ActivationStatus status) {
        if (status == null){
            return criterionRepository.findAll()
                    .stream()
                    .map(criterion -> new CriterionResponse(
                            criterion.getId(),
                            criterion.getCode(),
                            criterion.getName(),
                            criterion.getStatus(),
                            criterion.getDescription()
                    )).toList();
        }

        List<Criterion> criteria = criterionRepository.findByStatus(status);

        return criteria.stream().map(
                criterion -> new CriterionResponse(
                        criterion.getId(),
                        criterion.getCode(),
                        criterion.getName(),
                        criterion.getStatus(),
                        criterion.getDescription()
                )).toList();
    }

}
