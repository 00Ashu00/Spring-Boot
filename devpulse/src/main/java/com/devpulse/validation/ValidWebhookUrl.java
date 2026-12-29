package com.devpulse.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = WebhookUrlValidator.class)
@Documented
public @interface ValidWebhookUrl {
    String message() default "Webhook URL must be a valid https:// URL";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
