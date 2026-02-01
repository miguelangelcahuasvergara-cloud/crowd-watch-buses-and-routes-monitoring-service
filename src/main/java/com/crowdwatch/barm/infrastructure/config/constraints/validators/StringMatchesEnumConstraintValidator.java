package com.crowdwatch.barm.infrastructure.config.constraints.validators;

import java.util.Arrays;

import com.crowdwatch.barm.infrastructure.config.constraints.annotations.StringMatchesEnum;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class StringMatchesEnumConstraintValidator implements ConstraintValidator<StringMatchesEnum, String> {
    private Enum<?>[] enumConstants;
    @Override
    public void initialize(StringMatchesEnum constraintAnnotation) {
        enumConstants = constraintAnnotation.enumClass().getEnumConstants();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return Arrays.stream(enumConstants).anyMatch(e -> e.toString().equals(value));
    }
}
