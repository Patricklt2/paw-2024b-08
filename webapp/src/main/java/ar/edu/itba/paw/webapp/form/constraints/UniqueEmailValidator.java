package ar.edu.itba.paw.webapp.form.constraints;

import ar.edu.itba.paw.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class UniqueEmailValidator implements ConstraintValidator<UniqueEmail, Object> {
    private final UserService us;

    @Autowired
    public UniqueEmailValidator(UserService us) {
        this.us = us;
    }

    @Override
    public void initialize(UniqueEmail constraintAnnotation) {
    }

    @Override
    public boolean isValid(Object o, ConstraintValidatorContext constraintValidatorContext) {
        return us.findByEmail(o.toString()).isEmpty();
    }
}
