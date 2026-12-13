package br.udesc.ceavi.ppr.rangoja.pagamento;

public interface ProvedorPagamentoFactory {
    String getNomeProvedor();
    ValidadorAntifraude criarValidadorAntifraude();
    ProcessadorPagamento criarProcessadorPagamento();
    GeradorComprovante criarGeradorComprovante();
}
