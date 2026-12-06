import java.sql.*;
import java.util.ArrayList;
import java.util.UUID;

public class FiltroVendidosTest {
    static ProdutosDTO criar(ProdutosDAO dao,String nome) {
        ProdutosDTO produto=new ProdutosDTO();produto.setNome(nome);produto.setValor(765);produto.setStatus("A Venda");
        dao.cadastrarProduto(produto);return produto;
    }
    static void limpar(ProdutosDTO produto) throws Exception {
        if(produto!=null && produto.getId()!=null) try(Connection conn=new conectaDAO().connectDB();PreparedStatement statement=conn.prepareStatement("DELETE FROM produtos WHERE id = ? AND nome = ?")) {
            statement.setInt(1,produto.getId());statement.setString(2,produto.getNome());statement.executeUpdate();
        }
    }
    public static void main(String[] args) throws Exception {
        ProdutosDAO dao=new ProdutosDAO();int antes=dao.listarProdutosVendidos().size();
        ProdutosDTO vendido=null,disponivel=null;
        try {
            vendido=criar(dao,"Teste vendido "+UUID.randomUUID());
            disponivel=criar(dao,"Teste disponivel "+UUID.randomUUID());
            if(!dao.venderProduto(vendido.getId())) throw new AssertionError("Venda de teste falhou");
            ArrayList<ProdutosDTO> lista=dao.listarProdutosVendidos();
            int idVendido=vendido.getId(),idDisponivel=disponivel.getId();
            if(lista.size()!=antes+1 || lista.stream().anyMatch(p->!"Vendido".equals(p.getStatus()))
                    || lista.stream().noneMatch(p->p.getId()==idVendido)
                    || lista.stream().anyMatch(p->p.getId()==idDisponivel)
                    || dao.listarProdutosVendidos().size()!=lista.size()) throw new AssertionError("Filtro de vendidos incorreto");
            System.out.println("PASSOU: filtro inclui vendido, exclui A Venda e nao duplica registros em consultas repetidas.");
        } finally {limpar(vendido);limpar(disponivel);}
        if(dao.listarProdutosVendidos().size()!=antes) throw new AssertionError("Limpeza incompleta");
    }
}
