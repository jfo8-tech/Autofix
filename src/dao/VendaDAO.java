package dao;

import model.Venda;
import util.Conexao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VendaDAO {

    public void cadastrar(Venda venda) throws SQLException {

            String sql = "INSERT INTO vendas "
        + "(id_cliente, id_funcionario, id_veiculo, data_venda, "
        + "valor_veiculo, desconto, total, pagamento, venda, "
        + "marca_veiculo, modelo_veiculo, placa_veiculo) "
        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(
                     sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, venda.getIdCliente());
            stmt.setInt(2, venda.getIdFuncionario());
            stmt.setInt(3, venda.getIdVeiculo());
            stmt.setDate(4, java.sql.Date.valueOf(venda.getDataVenda()));
            stmt.setBigDecimal(5, venda.getValorVeiculo());
            stmt.setBigDecimal(6, venda.getDesconto());
            stmt.setBigDecimal(7, venda.getTotal());
            stmt.setString(8, venda.getPagamento());
            stmt.setString(9, venda.getVenda());
            stmt.setString(10, venda.getMarcaVeiculo());
            stmt.setString(11, venda.getModeloVeiculo());
            stmt.setString(12, venda.getPlacaVeiculo());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    venda.setIdVenda(rs.getInt(1));
                }
            }
        }
    }

    public List<Venda> listar() throws SQLException {

        List<Venda> vendas = new ArrayList<>();
        String sql = "SELECT * FROM vendas";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                vendas.add(mapearVenda(rs));
            }
        }

        return vendas;
    }

    public Venda buscarPorId(int id) throws SQLException {

        String sql = "SELECT * FROM vendas WHERE id_venda = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearVenda(rs);
                }
            }
        }

        return null;
    }

    public void atualizar(Venda venda) throws SQLException {

        String sql = "UPDATE vendas SET "
                + "id_cliente = ?, "
                + "id_funcionario = ?, "
                + "id_veiculo = ?, "
                + "data_venda = ?, "
                + "valor_veiculo = ?, "
                + "desconto = ?, "
                + "total = ?, "
                + "pagamento = ?, "
                + "venda = ?, "
                + "marca_veiculo = ?, "
                + "modelo_veiculo = ?, "
                + "placa_veiculo = ? "
                + "WHERE id_venda = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, venda.getIdCliente());
            stmt.setInt(2, venda.getIdFuncionario());
            stmt.setInt(3, venda.getIdVeiculo());
            stmt.setDate(4, java.sql.Date.valueOf(venda.getDataVenda()));
            stmt.setBigDecimal(5, venda.getValorVeiculo());
            stmt.setBigDecimal(6, venda.getDesconto());
            stmt.setBigDecimal(7, venda.getTotal());
            stmt.setString(8, venda.getPagamento());
            stmt.setString(9, venda.getVenda());
            stmt.setString(10, venda.getMarcaVeiculo());
            stmt.setString(11, venda.getModeloVeiculo());
            stmt.setString(12, venda.getPlacaVeiculo());
            stmt.setInt(13, venda.getIdVenda());

            stmt.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {

        String sql = "DELETE FROM vendas WHERE id_venda = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    private Venda mapearVenda(ResultSet rs) throws SQLException {

        Venda venda = new Venda();

        venda.setIdVenda(rs.getInt("id_venda"));
        venda.setIdCliente(rs.getInt("id_cliente"));
        venda.setIdFuncionario(rs.getInt("id_funcionario"));
        venda.setIdVeiculo(rs.getInt("id_veiculo"));
        venda.setDataVenda(rs.getDate("data_venda").toLocalDate());
        venda.setValorVeiculo(rs.getBigDecimal("valor_veiculo"));
        venda.setDesconto(rs.getBigDecimal("desconto"));
        venda.setTotal(rs.getBigDecimal("total"));
        venda.setMarcaVeiculo(rs.getString("marca_veiculo"));
        venda.setModeloVeiculo(rs.getString("modelo_veiculo"));
        venda.setPlacaVeiculo(rs.getString("placa_veiculo"));
        venda.setPagamento(rs.getString("pagamento"));
        venda.setVenda(rs.getString("venda"));

        return venda;
    }
    public int contarVendasRealizadas() throws SQLException {

    String sql = "SELECT COUNT(*) FROM vendas WHERE venda = 'concluida'";

    try (Connection conexao = Conexao.conectar();
         PreparedStatement stmt = conexao.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {

        if (rs.next()) {
            return rs.getInt(1);
        }
    }

    return 0;
}

public java.math.BigDecimal calcularTotalArrecadado() throws SQLException {

    String sql = "SELECT COALESCE(SUM(total), 0) FROM vendas WHERE venda = 'concluida'";

    try (Connection conexao = Conexao.conectar();
         PreparedStatement stmt = conexao.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {

        if (rs.next()) {
            return rs.getBigDecimal(1);
        }
    }

    return java.math.BigDecimal.ZERO;
}
}