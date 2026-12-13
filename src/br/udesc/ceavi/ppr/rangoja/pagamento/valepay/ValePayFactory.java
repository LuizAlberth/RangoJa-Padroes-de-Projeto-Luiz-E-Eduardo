package br.udesc.ceavi.ppr.rangoja.pagamento.valepay;

import br.udesc.ceavi.ppr.rangoja.pagamento.GeradorComprovante;
import br.udesc.ceavi.ppr.rangoja.pagamento.ProcessadorPagamento;
import br.udesc.ceavi.ppr.rangoja.pagamento.ProvedorPagamentoFactory;
import br.udesc.ceavi.ppr.rangoja.pagamento.ValidadorAntifraude;

public class ValePayFactory implements ProvedorPagamentoFactory {

    @Override
    public String getNomeProvedor() {
        return "ValePay (Pix / Carteira Digital)";
    }

    @Override
    public ValidadorAntifraude criarValidadorAntifraude() {
        return new AntifraudeValePay();
    }

    @Override
    public ProcessadorPagamento criarProcessadorPagamento() {
        return new ProcessadorValePay();
    }

    @Override
    public GeradorComprovante criarGeradorComprovante() {
        return new ComprovanteValePay();
    }
}
