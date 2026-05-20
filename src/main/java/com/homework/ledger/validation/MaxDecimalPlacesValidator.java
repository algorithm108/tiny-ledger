package com.homework.ledger.validation;

import java.math.BigDecimal;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class MaxDecimalPlacesValidator implements ConstraintValidator<MaxDecimalPlaces, BigDecimal> {

    private int maxDecimalPlaces;

    @Override
    public void initialize(MaxDecimalPlaces constraintAnnotation) {
        this.maxDecimalPlaces = constraintAnnotation.value();
    }

    @Override
    public boolean isValid(BigDecimal value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return value.scale() <= maxDecimalPlaces;
    }
}

