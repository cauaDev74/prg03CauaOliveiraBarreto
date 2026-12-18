package br.com.ifba.prg03cauaoliveirabarreto.service;

import br.com.ifba.infrastructure.exception.NegocioException;
import br.com.ifba.infrastructure.exception.PersistenciaException;
import br.com.ifba.prg03cauaoliveirabarreto.dao.UsuarioIDao;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Usuario;
import br.com.ifba.prg03cauaoliveirabarreto.exception.UsuarioNaoEncontradoException;
import java.util.List;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/** Regras de negócio de usuário. A infraestrutura é recebida pelo construtor. */
@Service
//Lombok gera o construtor com os atributos final (o Spring injeta o DAO por ele)
@RequiredArgsConstructor
//Lombok cria o atributo "log" (SLF4J) para registrar as mensagens no lugar do println
@Slf4j
public class UsuarioService implements UsuarioIService {
    //@NonNull: o construtor gerado lança NullPointerException se o DAO vier null
    @NonNull
    private final UsuarioIDao dao;

    //BCrypt: guarda só o hash da senha (static: fica fora do construtor gerado pelo Lombok)
    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    /** Valida e salva um novo usuário. */
    @Override
    public Usuario save(Usuario usuario) {
        validarDados(usuario, true);
        validarLoginDisponivel(usuario);
        usuario.setNome(usuario.getNome().trim());
        usuario.setCpf(usuario.getCpf().trim());
        usuario.setEmail(usuario.getEmail().trim());
        usuario.setLogin(usuario.getLogin().trim());
        //a senha vai para o banco já em hash (tamanho e palavras proibidas foram checados em validarDados)
        usuario.setSenha(ENCODER.encode(usuario.getSenha()));
        //{} em vez de concatenação: o texto só é montado se o nível estiver ligado
        log.info("Salvando usuário: {}", usuario.getLogin());
        try {
            Usuario salvo = dao.save(usuario);
            log.info("Usuário cadastrado");
            return salvo;
        } catch (PersistenciaException e) {
            //registra a falha (com a causa) e repassa a exceção para a tela mostrar
            log.error("falha ao salvar o usuário {}", usuario.getLogin(), e);
            throw e;
        }
    }

    /** Valida e atualiza os dados de um usuário existente. */
    @Override
    public Usuario update(Usuario usuario) {
        validarDados(usuario, false);
        validarLoginDisponivel(usuario);
        usuario.setNome(usuario.getNome().trim());
        usuario.setCpf(usuario.getCpf().trim());
        usuario.setEmail(usuario.getEmail().trim());
        usuario.setLogin(usuario.getLogin().trim());
        return dao.update(usuario);
    }

    /** Verifica os campos obrigatórios e as regras de nome, CPF e senha. */
    private void validarDados(Usuario usuario, boolean validarSenha) {
        if (usuario == null || vazio(usuario.getNome()) || vazio(usuario.getCpf()) || vazio(usuario.getEmail())
                || vazio(usuario.getLogin()) || (validarSenha && vazio(usuario.getSenha()))) {
            throw new NegocioException("Preencha todos os campos obrigatórios.");
        }
        if (!ValidarUsuario.cpfValido(usuario.getCpf())) {
            throw new NegocioException("CPF inválido.");
        }
        if (validarSenha && !ValidarUsuario.senhaTemTamanhoMinimo(usuario.getSenha())) {
            throw new NegocioException("Senha muito fraca (mínimo 6 caracteres).");
        }
        if (validarSenha && ValidarUsuario.contemPalavraProibida(usuario.getSenha())) {
            throw new NegocioException("A senha contém uma palavra não permitida.");
        }
        if (ValidarUsuario.contemPalavraProibida(usuario.getNome())) {
            throw new NegocioException("O nome contém uma palavra não permitida.");
        }
    }

    /** Informa se o valor é nulo, vazio ou contém apenas espaços. */
    private boolean vazio(String valor) {
        return valor == null || valor.isBlank();
    }

    /** Verifica se o login já está sendo usado por outro usuário. */
    private void validarLoginDisponivel(Usuario usuario) {
        String login = usuario.getLogin().trim();

        //Task 04: pergunta só se existe (exists), em vez de buscar o usuário inteiro.
        //Cadastro (sem id): qualquer usuário com o login conta.
        //Edição (com id): só conta se for OUTRO usuário (pode manter o próprio login).
        boolean emUso = usuario.getId() == null
                ? dao.existsByLogin(login)
                : dao.existsByLoginAndIdNot(login, usuario.getId());

        if (emUso) {
            throw new NegocioException("Este login já está cadastrado.");
        }
    }

    /** Remove o usuário informado. */
    @Override
    public void delete(Usuario usuario) {
        dao.delete(usuario);
    }

    /** Busca um usuário pelo identificador. */
    @Override
    public Usuario findById(Long id) {
        return dao.findById(id);
    }

    /** Retorna todos os usuários cadastrados. */
    @Override
    public List<Usuario> findAll() {
        return dao.findAll();
    }

    /** Busca usuários pelo nome informado. */
    @Override
    public List<Usuario> findByNome(String termo) {
        //tira os espaços das pontas (antes quem fazia isso era o UsuarioDao)
        return dao.findByNome(termo == null ? "" : termo.trim());
    }

    /** Task 05: lista de contatos (usuários com telefone), filtrada por parte do nome. */
    @Override
    public List<Usuario> listarContatos(String trecho) {
        //termo nulo vira vazio: devolve todos os que têm telefone
        return dao.buscarContatosComTelefone(trecho == null ? "" : trecho.trim());
    }

    /** Confere as credenciais do usuário e informa se a autenticação foi bem-sucedida. */
    @Override
    public boolean autenticar(String login, String senha) {
        if (login == null || login.isBlank() || senha == null || senha.isEmpty()) {
            return false;
        }

        try {
            Usuario usuario = dao.findByLogin(login.trim());
            //matches compara a senha digitada com o hash guardado
            return ENCODER.matches(senha, usuario.getSenha());
        } catch (UsuarioNaoEncontradoException e) {
            //aviso: alguém tentou entrar com um login que não existe
            log.warn("login inexistente: {}", login.trim());
            return false;
        }
    }

    /** Busca o usuário pelo login (a tela usa depois de autenticar, para abrir a sessão). */
    @Override
    public Usuario findByLogin(String login) {
        return dao.findByLogin(login.trim());
    }
}
