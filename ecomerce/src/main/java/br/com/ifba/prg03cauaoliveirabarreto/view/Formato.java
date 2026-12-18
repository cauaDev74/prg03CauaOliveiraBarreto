package br.com.ifba.prg03cauaoliveirabarreto.view;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.table.DefaultTableModel;

//Pequenos ajudantes de tela: dinheiro em reais e tabela que não deixa editar a célula
final class Formato {

    private static final NumberFormat MOEDA = NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));

    private Formato() {
    }

    static String moeda(BigDecimal valor) {
        return MOEDA.format(valor);
    }

    static DefaultTableModel modeloTabela(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }
}
