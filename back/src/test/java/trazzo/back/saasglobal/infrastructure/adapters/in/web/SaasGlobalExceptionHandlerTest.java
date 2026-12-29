package trazzo.back.saasglobal.infrastructure.adapters.in.web;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.validation.FieldError;
import org.springframework.validation.BeanPropertyBindingResult;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import trazzo.back.saasglobal.domain.exception.InvalidTenantTransitionException;
import trazzo.back.saasglobal.domain.exception.RoleInUseException;
import trazzo.back.saasglobal.infrastructure.adapters.in.web.dto.ErrorResponse;

class SaasGlobalExceptionHandlerTest {

    private final SaasGlobalExceptionHandler handler = new SaasGlobalExceptionHandler();

    @Test
    void invalidTenantTransition_returns409WithMessage() {
        var response = handler.handleInvalidTenantTransition(new InvalidTenantTransitionException("bad transition"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody().status()).isEqualTo(409);
        assertThat(response.getBody().message()).isEqualTo("bad transition");
    }

    @Test
    void roleInUse_returns409WithMessage() {
        var response = handler.handleRoleInUse(new RoleInUseException("role assigned"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody().status()).isEqualTo(409);
        assertThat(response.getBody().message()).isEqualTo("role assigned");
    }

    @Test
    void errorResponseWithDetails_stampsTimestampAndKeepsDetails() {
        var details = List.of(new ErrorResponse.ValidationDetail("name", "required"));
        var before = LocalDateTime.now(ZoneId.systemDefault());

        var error = new ErrorResponse(400, "Validation Error", "invalid", details);

        assertThat(error.timestamp()).isBetween(before, LocalDateTime.now(ZoneId.systemDefault()));
        assertThat(error.details()).isEqualTo(details);
    }

    @Test
    void methodArgumentNotValid_returns400WithFieldDetails() {
        var bindingResult = new BeanPropertyBindingResult(new Object(), "request");
        bindingResult.addError(new FieldError("request", "name", "must not be blank"));
        var exception = mock(MethodArgumentNotValidException.class);
        when(exception.getBindingResult()).thenReturn(bindingResult);

        var response = handler.handleMethodArgumentNotValid(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().details())
                .containsExactly(new ErrorResponse.ValidationDetail("name", "must not be blank"));
    }
}
