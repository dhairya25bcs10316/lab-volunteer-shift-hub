package edu.sst.volunteershifthub.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TrimmedSizeValidator implements ConstraintValidator<TrimmedSize, String> {

    private int min;
    private int max;

    @Override
    public void initialize(TrimmedSize constraint) {
        min = constraint.min();
        max = constraint.max();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // Required fields and explicit JSON nulls are checked separately.
        if (value == null) {
            return true;
        }
        int length = value.strip().length();
        return length >= min && length <= max;
    }
}
