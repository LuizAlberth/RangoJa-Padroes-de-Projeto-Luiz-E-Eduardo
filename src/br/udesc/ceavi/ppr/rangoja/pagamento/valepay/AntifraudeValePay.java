package br.udesc.ceavi.ppr.rangoja.pagamento.valepay;

import br.udesc.ceavi.ppr.rangoja.dominio.Pedido;
import br.udesc.ceavi.ppr.rangoja.pagamento.ValidadorAntifraude;

import java.math.BigDecimal;

public class AntifraudeValePay implements ValidadorAntifraude {

    private static final BigDecimal LIMITE_INSTANTANEO = new BigDecimal("500.00");
    private String motivoRecusa = "";

    @Override
    public boolean aprovar(Pedido pedido) {
        if (pedido.calcularTotal().compareTo(BigDecimal.ZERO) <= 0) {
            motivoRecusa = "Valor total do pedido deve ser maior que zero.";
            return false;
        }
        if (pedido.calcularTotal().compareTo(LIMITE_INSTANTANEO) > 0) {
            motivoRecusa = "Transações instantâneas ValePay são limitadas a R$ " + LIMITE_INSTANTANEO + ".";
            return false;
        }
        motivoRecusa = "";
        return true;
    }

    @Override
    public String getMotivoRecusa() {
        return motivoRecusa;
    }
}