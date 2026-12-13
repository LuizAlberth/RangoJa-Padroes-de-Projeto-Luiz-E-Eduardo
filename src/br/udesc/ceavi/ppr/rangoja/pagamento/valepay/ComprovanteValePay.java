package br.udesc.ceavi.ppr.rangoja.pagamento.valepay;

import br.udesc.ceavi.ppr.rangoja.dominio.ItemPedido;
import br.udesc.ceavi.ppr.rangoja.dominio.Pedido;
import br.udesc.ceavi.ppr.rangoja.pagamento.GeradorComprovante;

import java.time.format.DateTimeFormatter;

public class ComprovanteValePay implements GeradorComprovante {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    public String gerar(Pedido pedido, String codigoAutorizacao) {
        StringBuilder sb = new StringBuilder();
        sb.append("============================================\n");
        sb.append("       COMPROVANTE DIGITAL — VALEPAY        \n");
        sb.append("     Liquidação Instantânea (Pix Local)     \n");
        sb.append("============================================\n");
        sb.append("Pedido:      ").append(pedido.getCodigo()).append("\n");
        sb.append("Data/Hora:   ").append(pedido.getDataHoraCriacao().format(FORMATTER)).append("\n");
        sb.append("Canal:       ").append(pedido.getCanalVenda().getDescricao()).append("\n");
        sb.append("Restaurante: ").append(pedido.getRestaurante().getNome()).append("\n");
        sb.append("Cliente:     ").append(pedido.getCliente().getNome()).append("\n");
        sb.append("--------------------------------------------\n");
        for (ItemPedido item : pedido.getItens()) {
            sb.append(" - ").append(item).append("\n");
        }
        sb.append("--------------------------------------------\n");
        sb.append("Subtotal:         R$ ").append(pedido.calcularSubtotal()).append("\n");
        sb.append("Taxa de Entrega:  R$ ").append(pedido.getTaxaEntrega()).append("\n");
        sb.append("Taxa de Serviço:  R$ ").append(pedido.getTaxaServico()).append("\n");
        sb.append("Taxa Atendimento: R$ ").append(pedido.getTaxaAtendimento()).append("\n");
        sb.append("TOTAL PAGO:       R$ ").append(pedido.calcularTotal()).append("\n");
        sb.append("Chave Transação:  ").append(codigoAutorizacao).append("\n");
        sb.append("============================================");
        return sb.toString();
    }
}
