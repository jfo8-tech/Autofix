
package service;

import dao.FuncionarioDAO;
import model.Funcionario;

import java.sql.SQLException;
import java.util.List;

public class FuncionarioService {

    private final FuncionarioDAO funcionarioDAO;

    public FuncionarioService() {
        this.funcionarioDAO = new FuncionarioDAO();
    }

    // CADASTRAR FUNCIONÁRIO
    public void cadastrar(Funcionario funcionario) throws SQLException {

        validarFuncionario(funcionario);

        if (funcionarioDAO.buscarPorCpf(funcionario.getCpf()) != null) {
            throw new IllegalArgumentException(
                    "Este CPF já está cadastrado!"
            );
        }

        funcionarioDAO.cadastrar(funcionario);
    }

    // LISTAR FUNCIONÁRIOS
    public List<Funcionario> listar() throws SQLException {
        return funcionarioDAO.listar();
    }

    // BUSCAR FUNCIONÁRIO POR ID
    public Funcionario buscarPorId(int id) throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException("ID inválido!");
        }

        return funcionarioDAO.buscarPorId(id);
    }

    // BUSCAR FUNCIONÁRIO POR CPF
    public Funcionario buscarPorCpf(String cpf) throws SQLException {

        if (cpf == null || cpf.trim().isEmpty()) {
            throw new IllegalArgumentException("CPF obrigatório!");
        }

        return funcionarioDAO.buscarPorCpf(cpf);
    }

    // ATUALIZAR FUNCIONÁRIO
    public void atualizar(Funcionario funcionario) throws SQLException {

        validarFuncionario(funcionario);

        if (funcionario.getIdFuncionario() <= 0) {
            throw new IllegalArgumentException(
                    "ID do funcionário inválido!"
            );
        }

        Funcionario existente =
                funcionarioDAO.buscarPorCpf(funcionario.getCpf());

        if (existente != null
                && existente.getIdFuncionario()
                != funcionario.getIdFuncionario()) {

            throw new IllegalArgumentException(
                    "Este CPF já pertence a outro funcionário!"
            );
        }

        funcionarioDAO.atualizar(funcionario);
    }

    // EXCLUIR FUNCIONÁRIO
    public void excluir(int id) throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException("ID inválido!");
        }

        funcionarioDAO.excluir(id);
    }

    // VALIDAR DADOS DO FUNCIONÁRIO
    private void validarFuncionario(Funcionario funcionario) {

        if (funcionario == null) {
            throw new IllegalArgumentException(
                    "Funcionário não informado!"
            );
        }

        if (funcionario.getNome() == null
                || funcionario.getNome().trim().isEmpty()) {
            throw new IllegalArgumentException("Nome obrigatório!");
        }

        if (funcionario.getCpf() == null
                || funcionario.getCpf().trim().isEmpty()) {
            throw new IllegalArgumentException("CPF obrigatório!");
        }

        if (funcionario.getCargo() == null
                || funcionario.getCargo().trim().isEmpty()) {
            throw new IllegalArgumentException("Cargo obrigatório!");
        }
    }
}