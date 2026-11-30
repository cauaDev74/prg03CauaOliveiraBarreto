package br.com.ifba.prg03cauaoliveirabarreto;

import br.com.ifba.infrastructure.util.FlywayUtil;
import br.com.ifba.usuario.controller.UsuarioController;
import br.com.ifba.usuario.controller.UsuarioIController;
import br.com.ifba.usuario.dao.UsuarioDao;
import br.com.ifba.usuario.dao.UsuarioIDao;
import br.com.ifba.usuario.service.UsuarioIService;
import br.com.ifba.usuario.service.UsuarioService;
import br.com.ifba.usuario.view.LoginView;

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
