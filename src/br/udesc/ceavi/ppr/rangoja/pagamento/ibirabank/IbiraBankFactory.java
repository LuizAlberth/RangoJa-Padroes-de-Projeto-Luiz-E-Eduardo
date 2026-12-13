package br.udesc.ceavi.ppr.rangoja.pagamento.ibirabank;

import br.udesc.ceavi.ppr.rangoja.pagamento.GeradorComprovante;
import br.udesc.ceavi.ppr.rangoja.pagamento.ProcessadorPagamento;
import br.udesc.ceavi.ppr.rangoja.pagamento.ProvedorPagamentoFactory;
import br.udesc.ceavi.ppr.rangoja.pagamento.ValidadorAntifraude;

public class IbiraBankFactory implements ProvedorPagamentoFactory {

    @Override
    public String getNomeProvedor() {
        return "IbiraBank (Cartão Crédito/Débito)";
    }

    @Override
    public ValidadorAntifraude criarValidadorAntifraude() {
        return new AntifraudeIbiraBank();
    }

    @Override
    public ProcessadorPagamento criarProcessadorPagamento() {
        return new ProcessadorIbiraBank();
    }

    @Override
    public GeradorComprovante criarGeradorComprovante() {
        return new ComprovanteIbiraBank();
    }
}