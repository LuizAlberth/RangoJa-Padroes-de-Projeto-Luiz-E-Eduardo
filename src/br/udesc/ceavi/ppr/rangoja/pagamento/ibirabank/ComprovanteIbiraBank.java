package br.udesc.ceavi.ppr.rangoja.pagamento.ibirabank;

import br.udesc.ceavi.ppr.rangoja.dominio.ItemPedido;
import br.udesc.ceavi.ppr.rangoja.dominio.Pedido;
import br.udesc.ceavi.ppr.rangoja.pagamento.GeradorComprovante;

import java.time.format.DateTimeFormatter;

public class ComprovanteIbiraBank implements GeradorComprovante {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    public String gerar(Pedido pedido, String codigoAutorizacao) {
        StringBuilder sb = new StringBuilder();
        sb.append("--------------------------------------------\n");
        sb.append("       IBIRABANK S.A. — VIA DO CLIENTE      \n");
        sb.append("      Autorização de Crédito / Débito       \n");
        sb.append("--------------------------------------------\n");
        sb.append("NSU Autorização: ").append(codigoAutorizacao).append("\n");
        sb.append("Pedido:          ").append(pedido.getCodigo()).append("\n");
        sb.append("Estabelecimento: ").append(pedido.getRestaurante().getNome()).append("\n");
        sb.append("Portador:        ").append(pedido.getCliente().getNome()).append("\n");
        sb.append("Data:            ").append(pedido.getDataHoraCriacao().format(FORMATTER)).append("\n");
        sb.append("--------------------------------------------\n");
        for (ItemPedido item : pedido.getItens()) {
            sb.append(" * ").append(item).append("\n");
        }
        sb.append("--------------------------------------------\n");
        sb.append("Subtotal Itens:   R$ ").append(pedido.calcularSubtotal()).append("\n");
        sb.append("Frete + Taxas:    R$ ").append(
                pedido.getTaxaEntrega().add(pedido.getTaxaServico()).add(pedido.getTaxaAtendimento())
        ).append("\n");
        sb.append("VALOR AUTORIZADO: R$ ").append(pedido.calcularTotal()).append("\n");
        sb.append("Status Antifraude: APROVADO (Risco Baixo)\n");
        sb.append("--------------------------------------------");
        return sb.toString();
    }
}