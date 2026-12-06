import java.sql.*;
import java.util.UUID;

public class SalvarProdutoTest {
    public static void main(String[] args) throws Exception {
        ProdutosDTO produto = new ProdutosDTO();
        String nome = "Teste d'agua " + UUID.randomUUID();
        produto.setNome(nome);
        produto.setValor(123);
        produto.setStatus("A Venda");
        try {
            new ProdutosDAO().cadastrarProduto(produto);
            if (produto.getId() == null || produto.getId() <= 0) throw new AssertionError("ID nao gerado");
            try (Connection conn = new conectaDAO().connectDB();
                 PreparedStatement query = conn.prepareStatement("SELECT nome, valor, status FROM produtos WHERE id = ?")) {
                query.setInt(1, produto.getId());
                try (ResultSet result = query.executeQuery()) {
                    if (!result.next() || !nome.equals(result.getString("nome"))
                            || result.getInt("valor") != 123 || !"A Venda".equals(result.getString("status"))) {
                        throw new AssertionError("Produto gravado incorretamente");
                    }
                }
            }
            System.out.println("PASSOU: INSERT real, ID gerado e leitura em outra conexao; nome com apostrofo preservado.");
        } finally {
            if (produto.getId() != null) {
                try (Connection conn = new conectaDAO().connectDB();
                     PreparedStatement cleanup = conn.prepareStatement("DELETE FROM produtos WHERE id = ? AND nome = ?")) {
                    cleanup.setInt(1, produto.getId());
                    cleanup.setString(2, nome);
                    cleanup.executeUpdate();
                    System.out.println("Registro temporario do teste removido; dados anteriores preservados.");
                }
            }
        }
    }
}
