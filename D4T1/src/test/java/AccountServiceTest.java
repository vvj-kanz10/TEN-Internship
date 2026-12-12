import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    AccountRepository repository;

    @InjectMocks
    AccountService service;

    private static BigDecimal money(String value) {
        return new BigDecimal(value);
    }

    private void stored(String id, String balance) {
        // doReturn style lets one test stub two different accounts safely
        doReturn(Optional.of(new Account(id, "Owner", money(balance))))
                .when(repository).findById(id);
    }

    @Test
    void openSavesNewAccountWithZeroBalance() {
        when(repository.findById("A1")).thenReturn(Optional.empty());

        Account account = service.open("A1", "  Asha ");

        assertEquals(new Account("A1", "Asha", BigDecimal.ZERO), account);
        verify(repository).save(account);
    }

    @Test
    void openRejectsDuplicateId() {
        stored("A1", "0");

        assertThrows(IllegalStateException.class, () -> service.open("A1", "Asha"));
        verify(repository, never()).save(any());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void openRejectsBlankOwner(String owner) {
        assertThrows(IllegalArgumentException.class, () -> service.open("A1", owner));
        verifyNoInteractions(repository);
    }

    @Test
    void depositAddsToBalance() {
        stored("A1", "100");

        Account result = service.deposit("A1", money("50.50"));

        assertEquals(money("150.50"), result.balance());
        verify(repository).save(result);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"0", "-10"})
    void depositRejectsBadAmount(BigDecimal amount) {
        assertThrows(IllegalArgumentException.class, () -> service.deposit("A1", amount));
        verifyNoInteractions(repository);
    }

    @Test
    void depositRejectsUnknownAccount() {
        when(repository.findById("X")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.deposit("X", money("10")));
        verify(repository, never()).save(any());
    }

    @Test
    void withdrawAllowsTakingTheFullBalance() {
        stored("A1", "100");

        assertEquals(money("0"), service.withdraw("A1", money("100")).balance());
    }

    @Test
    void withdrawRejectsOverdraft() {
        stored("A1", "100");

        assertThrows(IllegalStateException.class, () -> service.withdraw("A1", money("100.01")));
        verify(repository, never()).save(any());
    }

    @Test
    void transferUpdatesBothAccounts() {
        stored("A1", "500");
        stored("B1", "100");

        service.transfer("A1", "B1", money("200"));

        verify(repository).save(new Account("A1", "Owner", money("300")));
        verify(repository).save(new Account("B1", "Owner", money("300")));
    }

    @Test
    void transferSavesNothingWhenReceiverIsMissing() {
        stored("A1", "500");
        doReturn(Optional.empty()).when(repository).findById("B1");

        assertThrows(IllegalArgumentException.class,
                () -> service.transfer("A1", "B1", money("200")));
        verify(repository, never()).save(any());
    }

    @Test
    void transferRejectsSameAccount() {
        assertThrows(IllegalArgumentException.class,
                () -> service.transfer("A1", "A1", money("10")));
        verifyNoInteractions(repository);
    }
}
