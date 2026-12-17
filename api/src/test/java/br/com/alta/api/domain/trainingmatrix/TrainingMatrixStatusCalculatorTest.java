package br.com.alta.api.domain.trainingmatrix;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TrainingMatrixStatusCalculatorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 16);
    private static final LocalDate COMPLETION = LocalDate.of(2025, 12, 16);

    @Test
    void noCompletionIsPending() {
        assertEquals(
                TrainingMatrixStatus.PENDENTE,
                TrainingMatrixStatusCalculator.calculate(null, null, TODAY, 30));
    }

    @Test
    void noValidityNeverExpires() {
        assertEquals(
                TrainingMatrixStatus.EM_DIA,
                TrainingMatrixStatusCalculator.calculate(COMPLETION, null, TODAY, 30));
    }

    @Test
    void pastExpirationIsExpired() {
        assertEquals(
                TrainingMatrixStatus.VENCIDO,
                TrainingMatrixStatusCalculator.calculate(
                        COMPLETION, TODAY.minusDays(1), TODAY, 30));
    }

    @Test
    void expirationWithinAlertWindowIsExpiringSoon() {
        assertEquals(
                TrainingMatrixStatus.PROXIMO_VENCIMENTO,
                TrainingMatrixStatusCalculator.calculate(
                        COMPLETION, TODAY.plusDays(10), TODAY, 30));
    }

    @Test
    void expirationOnAlertBoundaryIsExpiringSoon() {
        assertEquals(
                TrainingMatrixStatus.PROXIMO_VENCIMENTO,
                TrainingMatrixStatusCalculator.calculate(
                        COMPLETION, TODAY.plusDays(30), TODAY, 30));
    }

    @Test
    void expirationBeyondAlertWindowIsUpToDate() {
        assertEquals(
                TrainingMatrixStatus.EM_DIA,
                TrainingMatrixStatusCalculator.calculate(
                        COMPLETION, TODAY.plusDays(60), TODAY, 30));
    }

    @Test
    void expirationDateUsesValidityMonths() {
        assertEquals(
                COMPLETION.plusMonths(12),
                TrainingMatrixStatusCalculator.expirationDate(COMPLETION, 12));
    }

    @Test
    void noValidityDoesNotInventExpiration() {
        assertNull(TrainingMatrixStatusCalculator.expirationDate(COMPLETION, null));
    }

    @Test
    void nextRecyclingUsesConfiguredInterval() {
        assertEquals(
                COMPLETION.plusMonths(6),
                TrainingMatrixStatusCalculator.nextRecyclingDate(COMPLETION, 6));
    }
}
