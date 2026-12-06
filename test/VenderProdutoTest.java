import java.sql.*;
import java.util.UUID;

public class VenderProdutoTest {
    public static void main(String[] args) throws Exception {
        ProdutosDAO dao=new ProdutosDAO();
        ProdutosDTO produto=new ProdutosDTO();
        produto.setNome("Teste de venda "+UUID.randomUUID());produto.setValor(321);produto.setStatus("A Venda");
        try {
            dao.cadastrarProduto(produto);
            if(!dao.venderProduto(produto.getId())) throw new AssertionError("Venda nao registrada");
            try(Connection conn=new conectaDAO().connectDB();PreparedStatement query=conn.prepareStatement("SELECT status FROM produtos WHERE id = ?")) {
                query.setInt(1,produto.getId());
                try(ResultSet result=query.executeQuery()) {
                    if(!result.next() || !"Vendido".equals(result.getString(1))) throw new AssertionError("Status incorreto");
                }
            }
            if(dao.venderProduto(produto.getId())) throw new AssertionError("Revenda indevida");
            if(dao.venderProduto(Integer.MAX_VALUE)) throw new AssertionError("ID inexistente aceito");
            try {dao.venderProduto(0);throw new AssertionError("ID zero aceito");} catch(IllegalArgumentException esperado) {}
            System.out.println("PASSOU: venderProduto persistiu Vendido; revenda, ID inexistente e ID zero tratados.");
        } finally {
            if(produto.getId()!=null) try(Connection conn=new conectaDAO().connectDB();PreparedStatement cleanup=conn.prepareStatement("DELETE FROM produtos WHERE id = ? AND nome = ?")) {
                cleanup.setInt(1,produto.getId());cleanup.setString(2,produto.getNome());cleanup.executeUpdate();
            }
        }
    }
}
