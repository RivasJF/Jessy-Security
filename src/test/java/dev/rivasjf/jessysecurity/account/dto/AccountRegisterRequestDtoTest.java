package dev.rivasjf.jessysecurity.account.dto;

import dev.rivasjf.jessysecurity.account.dto.request.AccountAdditionalInformationRegisterRequestDto;
import dev.rivasjf.jessysecurity.account.dto.request.AccountRegisterRequestDto;
import dev.rivasjf.jessysecurity.account.entitie.AdditionalInformationType;
import dev.rivasjf.jessysecurity.account.entitie.CategoryAccount;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class AccountRegisterRequestDtoTest {
    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setup() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }


    @Test
    void validRequest_noViolations() {


        List<AccountAdditionalInformationRegisterRequestDto> additionalInfoList = List.of(
                new AccountAdditionalInformationRegisterRequestDto(
                        AdditionalInformationType.PASSWORD,
                        "4168834678",
                        "43789329"
                ), new AccountAdditionalInformationRegisterRequestDto(
                        AdditionalInformationType.EMAIL,
                        "4168834678",
                        "43789329"
                ));

        var dto = new AccountRegisterRequestDto(
                "AccountTest",
                "user@example.com",
                "This is a test account",
                CategoryAccount.SOCIAL_MEDIA,
                additionalInfoList);

        Set<ConstraintViolation<AccountRegisterRequestDto>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty());
    }

    @Test
    void validNullDescriptionAndAdditionalInformation_noViolations() {
        var dto = new AccountRegisterRequestDto(
                "AccountTest",
                "user@example.com",
                null,
                CategoryAccount.SOCIAL_MEDIA,
                null
        );

        Set<ConstraintViolation<AccountRegisterRequestDto>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty());
    }

    @Test
    void nullCategory_hasViolations() {
        var dto = new AccountRegisterRequestDto(
                "AccountTest",
                "user@example.com",
                "This is a test account",
                null,
                null
        );

        Set<ConstraintViolation<AccountRegisterRequestDto>> violations = validator.validate(dto);
        assertTrue(violations.stream().anyMatch(v -> "Category cannot be empty".equals(v.getMessage())));
    }
}
