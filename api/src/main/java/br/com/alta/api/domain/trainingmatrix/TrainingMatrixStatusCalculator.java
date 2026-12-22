package br.com.alta.api.domain.trainingmatrix;

import java.time.LocalDate;

/**
 * Regras puras de validade, reciclagem e situação de um treinamento.
 * Sem dependência de banco para poder ser testada isoladamente.
 */
public final class TrainingMatrixStatusCalculator {

    private TrainingMatrixStatusCalculator() {
    }

    public static LocalDate expirationDate(LocalDate lastCompletion, Integer validityMonths) {
        if (lastCompletion == null || validityMonths == null || validityMonths <= 0) {
            return null;
        }
        return lastCompletion.plusMonths(validityMonths);
    }

    public static LocalDate nextRecyclingDate(LocalDate lastCompletion, Integer recyclingMonths) {
        if (lastCompletion == null || recyclingMonths == null || recyclingMonths <= 0) {
            return null;
        }
        return lastCompletion.plusMonths(recyclingMonths);
    }

    public static TrainingMatrixStatus calculate(
            LocalDate lastCompletion,
            LocalDate expirationDate,
            LocalDate today,
            int alertDaysBefore
    ) {
        if (lastCompletion == null) {
            return TrainingMatrixStatus.PENDENTE;
        }
        if (expirationDate == null) {
            return TrainingMatrixStatus.EM_DIA;
        }
        if (expirationDate.isBefore(today)) {
            return TrainingMatrixStatus.VENCIDO;
        }
        if (!expirationDate.isAfter(today.plusDays(Math.max(alertDaysBefore, 0)))) {
            return TrainingMatrixStatus.PROXIMO_VENCIMENTO;
        }
        return TrainingMatrixStatus.EM_DIA;
    }
}
