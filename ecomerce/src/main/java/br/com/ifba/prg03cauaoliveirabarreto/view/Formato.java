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

    private static final java.time.format.DateTimeFormatter DATA_HORA =
            java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    static String dataHora(java.time.LocalDateTime data) {
        return DATA_HORA.format(data);
    }

    //Lê o valor de um spinner já confirmando o que foi digitado: sem isso, clicar no botão com o
    //cursor ainda no campo devolve o valor antigo (o spinner só confirma ao perder o foco)
    static int inteiro(javax.swing.JSpinner spinner) {
        try {
            spinner.commitEdit();
        } catch (java.text.ParseException e) {
            //texto inválido (ex.: letras): mantém o último valor válido do spinner
        }
        return (Integer) spinner.getValue();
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
