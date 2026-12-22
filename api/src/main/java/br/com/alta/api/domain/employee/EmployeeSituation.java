package br.com.alta.api.domain.employee;

/**
 * Situação do colaborador em relação ao próximo vencimento de treinamento.
 * A regra é centralizada aqui para que lista e dashboard não divirjam.
 */
public enum EmployeeSituation {
    OK,
    WARN,
    DANGER,
    NONE
}
