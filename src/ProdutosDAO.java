import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class ProdutosDAO {

    public void cadastrarProduto(ProdutosDTO produto) {
        if (produto == null || produto.getNome() == null || produto.getNome().isBlank()) {
            throw new IllegalArgumentException("Informe o nome do produto.");
        }
        if (produto.getValor() == null || produto.getValor() <= 0) {
            throw new IllegalArgumentException("Informe um valor inteiro maior que zero.");
        }
        if (produto.getStatus() == null || produto.getStatus().isBlank()) {
            throw new IllegalArgumentException("Informe o status do produto.");
        }
        String sql = "INSERT INTO produtos (nome, valor, status) VALUES (?, ?, ?)";
        try (Connection conn = new conectaDAO().connectDB();
             PreparedStatement prep = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            prep.setString(1, produto.getNome().trim());
            prep.setInt(2, produto.getValor());
            prep.setString(3, produto.getStatus());
            if (prep.executeUpdate() != 1) {
                throw new SQLException("O banco nao confirmou a inclusao do produto.");
            }
            try (ResultSet chaves = prep.getGeneratedKeys()) {
                if (chaves.next()) {
                    produto.setId(chaves.getInt(1));
                }
            }
        } catch (SQLException erro) {
            throw new IllegalStateException("Nao foi possivel cadastrar o produto no banco de dados.", erro);
        }
    }

    public ArrayList<ProdutosDTO> listarProdutos() {
        ArrayList<ProdutosDTO> listagem = new ArrayList<>();
        String sql = "SELECT id, nome, valor, status FROM produtos ORDER BY id";
        try (Connection conn = new conectaDAO().connectDB();
             PreparedStatement prep = conn.prepareStatement(sql);
             ResultSet result = prep.executeQuery()) {
            while (result.next()) {
                ProdutosDTO produto = new ProdutosDTO();
                produto.setId(result.getInt("id"));
                produto.setNome(result.getString("nome"));
                produto.setValor(result.getInt("valor"));
                produto.setStatus(result.getString("status"));
                listagem.add(produto);
            }
            return listagem;
        } catch (SQLException erro) {
            throw new IllegalStateException("Não foi possível consultar os produtos no banco de dados.", erro);
        }
    }

    public boolean venderProduto(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Informe um ID inteiro maior que zero.");
        }
        String sql = "UPDATE produtos SET status = ? WHERE id = ? AND (status IS NULL OR status <> ?)";
        try (Connection conn = new conectaDAO().connectDB();
             PreparedStatement prep = conn.prepareStatement(sql)) {
            prep.setString(1, "Vendido");
            prep.setInt(2, id);
            prep.setString(3, "Vendido");
            return prep.executeUpdate() == 1;
        } catch (SQLException erro) {
            throw new IllegalStateException("Não foi possível registrar a venda no banco de dados.", erro);
        }
    }

    public ArrayList<ProdutosDTO> listarProdutosVendidos() {
        ArrayList<ProdutosDTO> vendidos = new ArrayList<>();
        String sql = "SELECT id, nome, valor, status FROM produtos WHERE status = ? ORDER BY id";
        try (Connection conn = new conectaDAO().connectDB();
             PreparedStatement prep = conn.prepareStatement(sql)) {
            prep.setString(1, "Vendido");
            try (ResultSet result = prep.executeQuery()) {
                while (result.next()) {
                    ProdutosDTO produto = new ProdutosDTO();
                    produto.setId(result.getInt("id"));
                    produto.setNome(result.getString("nome"));
                    produto.setValor(result.getInt("valor"));
                    produto.setStatus(result.getString("status"));
                    vendidos.add(produto);
                }
            }
            return vendidos;
        } catch (SQLException erro) {
            throw new IllegalStateException("Não foi possível consultar os produtos vendidos.", erro);
        }
    }
}
