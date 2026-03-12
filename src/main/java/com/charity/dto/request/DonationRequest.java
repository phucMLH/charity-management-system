package com.charity.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DonationRequest {

    @NotNull
    @Positive
    private BigDecimal amount;

    @Size(max = 500)
    private String message;

    private Boolean anonymous = false;

    @Size(max = 100)
    private String paymentMethod;
}
