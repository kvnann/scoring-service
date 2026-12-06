package com.intech.scoring.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

    @JsonIgnore
    private int id;

    private BigDecimal salary;

    private int loanCount;

    private BigDecimal accountBalance;

    private int age;

    private String gender;

    private boolean hasDefaultHistory;
}
