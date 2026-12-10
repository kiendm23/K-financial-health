package com.fianceapp.api.bill.application.usecase;

import com.fianceapp.api.bill.application.model.BillPageResponse;
import com.fianceapp.api.bill.application.model.BillResponse;
import com.fianceapp.api.bill.application.model.CreateBillRequest;
import com.fianceapp.api.bill.application.model.GetBillsRequest;
import com.fianceapp.api.bill.application.model.UpdateBillRequest;

public interface BillUseCase {
    BillResponse create(CreateBillRequest request);

    BillPageResponse getBills(GetBillsRequest request);

    BillResponse getById(Long userId, Long billId);

    BillResponse update(UpdateBillRequest request);
}
