package com.intech.scoring.service;

import com.intech.scoring.dto.Customer;
import com.intech.scoring.dto.ScoringResult;

public interface ScoringService {

    ScoringResult evaluateCustomer(Customer customer);
}
