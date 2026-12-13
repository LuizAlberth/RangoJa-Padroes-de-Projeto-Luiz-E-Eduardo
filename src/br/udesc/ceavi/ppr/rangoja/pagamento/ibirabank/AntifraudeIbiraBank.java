package br.udesc.ceavi.ppr.rangoja.pagamento.ibirabank;

import br.udesc.ceavi.ppr.rangoja.dominio.CanalVenda;
import br.udesc.ceavi.ppr.rangoja.dominio.Pedido;
import br.udesc.ceavi.ppr.rangoja.pagamento.ValidadorAntifraude;

import java.math.BigDecimal;

public class AntifraudeIbiraBank implements ValidadorAntifraude {

    private static final BigDecimal LIMITE_CREDITO = new BigDecimal("2500.00");
    private String motivoRecusa = "";

    @Override
    public boolean aprovar(Pedido pedido) {
        if (pedido.calcularTotal().compareTo(LIMITE_CREDITO) > 0) {
            motivoRecusa = "Valor excede o limite de segurança de crédito (R$ " + LIMITE_CREDITO + ").";
            return false;
        }
        if (pedido.getCanalVenda() != CanalVenda.BALCAO
                && (pedido.getCliente().getTelefone() == null || pedido.getCliente().getTelefone().isBlank())) {
            motivoRecusa = "IbiraBank exige telefone cadastrado para pedidos com entrega.";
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