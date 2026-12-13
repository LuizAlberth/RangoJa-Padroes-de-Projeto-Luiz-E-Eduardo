package br.udesc.ceavi.ppr.rangoja.pagamento;

import br.udesc.ceavi.ppr.rangoja.dominio.Pedido;

import java.util.Objects;

public class ServicoPagamento {

    public ResultadoPagamento processarPagamento(Pedido pedido, ProvedorPagamentoFactory factory) {
        Objects.requireNonNull(pedido, "Pedido obrigatório.");
        Objects.requireNonNull(factory, "Fábrica do provedor de pagamento obrigatória.");

        if (pedido.isPago()) {
            return new ResultadoPagamento(false, null, "Este pedido já foi pago anteriormente.", "");
        }

        ValidadorAntifraude antifraude = factory.criarValidadorAntifraude();
        if (!antifraude.aprovar(pedido)) {
            return new ResultadoPagamento(
                    false,
                    null,
                    "Pagamento recusado pelo antifraude (" + factory.getNomeProvedor() + "): "
                            + antifraude.getMotivoRecusa(),
                    ""
            );
        }

        ProcessadorPagamento processador = factory.criarProcessadorPagamento();
        String codigoAutorizacao = processador.autorizar(pedido);
        pedido.marcarComoPago();

        GeradorComprovante geradorComprovante = factory.criarGeradorComprovante();
        String comprovante = geradorComprovante.gerar(pedido, codigoAutorizacao);

        return new ResultadoPagamento(
                true,
                codigoAutorizacao,
                "Pagamento aprovado via " + factory.getNomeProvedor() + ".",
                comprovante
        );
    }
}
