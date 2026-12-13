package br.udesc.ceavi.ppr.rangoja.pagamento;

public record ResultadoPagamento(
        boolean aprovado,
        String codigoAutorizacao,
        String mensagem,
        String comprovante
) {
}
