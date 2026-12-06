import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class ProdutosDAO {

    private final ArrayList<ProdutosDTO> listagem = new ArrayList<>();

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
        return listagem;
    }
}
