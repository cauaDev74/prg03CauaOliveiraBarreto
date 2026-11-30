package br.com.ifba.prg03cauaoliveirabarreto;

import br.com.ifba.infrastructure.util.FlywayUtil;
import br.com.ifba.prg03cauaoliveirabarreto.controller.UsuarioController;
import br.com.ifba.prg03cauaoliveirabarreto.controller.UsuarioIController;
import br.com.ifba.prg03cauaoliveirabarreto.dao.UsuarioDao;
import br.com.ifba.prg03cauaoliveirabarreto.dao.UsuarioIDao;
import br.com.ifba.prg03cauaoliveirabarreto.service.UsuarioIService;
import br.com.ifba.prg03cauaoliveirabarreto.service.UsuarioService;
import br.com.ifba.prg03cauaoliveirabarreto.view.LoginView;

/**
 * Ponto de composição: é o único lugar que conhece as classes concretas.
 * Monta a pilha de baixo para cima e entrega cada peça pronta à de cima
 * (injeção de dependência por construtor).
 */
public class Prg03CauaOliveiraBarreto {
    public static void main(String[] args) {
        FlywayUtil.migrar();

        UsuarioIDao dao = new UsuarioDao();
        UsuarioIService service = new UsuarioService(dao);
        UsuarioIController controller = new UsuarioController(service);

        java.awt.EventQueue.invokeLater(() -> new LoginView(controller).setVisible(true));
    }
}
