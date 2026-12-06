import java.lang.reflect.Method;
import java.sql.*;
import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.*;

public class ListagemTest {
    public static void main(String[] args) throws Exception {
        ProdutosDAO dao=new ProdutosDAO();
        int antes=dao.listarProdutos().size();
        ProdutosDTO produto=new ProdutosDTO();
        produto.setNome("Teste de listagem "+UUID.randomUUID());
        produto.setValor(456);
        produto.setStatus("A Venda");
        try {
            dao.cadastrarProduto(produto);
            ArrayList<ProdutosDTO> primeira=dao.listarProdutos();
            ArrayList<ProdutosDTO> segunda=dao.listarProdutos();
            if(primeira.size()!=antes+1 || segunda.size()!=primeira.size()) {
                throw new AssertionError("Consulta repetida duplicou ou omitiu registros");
            }
            ProdutosDTO encontrado=primeira.stream().filter(p->p.getId().equals(produto.getId())).findFirst().orElseThrow();
            if(!produto.getNome().equals(encontrado.getNome()) || encontrado.getValor()!=456
                    || !"A Venda".equals(encontrado.getStatus())) throw new AssertionError("Mapeamento incorreto");
            AtomicReference<Throwable> falha=new AtomicReference<>();
            SwingUtilities.invokeAndWait(()->{
                cadastroVIEW cadastro=new cadastroVIEW();
                listagemVIEW listagem=null;
                try {
                    TelaCadastroTest.campo(cadastro,"btnProdutos",JButton.class).doClick();
                    for(java.awt.Window window:java.awt.Window.getWindows()) {
                        if(window instanceof listagemVIEW && window.isShowing()) listagem=(listagemVIEW)window;
                    }
                    if(listagem==null) throw new AssertionError("Navegacao nao abriu a listagem");
                    JTable tabela=TelaCadastroTest.campo(listagem,"listaProdutos",JTable.class);
                    if(tabela.getRowCount()!=primeira.size()) throw new AssertionError("Tabela incompleta");
                    boolean presente=false;
                    for(int i=0;i<tabela.getRowCount();i++) {
                        if(produto.getId().equals(tabela.getValueAt(i,0))
                                && produto.getNome().equals(tabela.getValueAt(i,1))
                                && Integer.valueOf(456).equals(tabela.getValueAt(i,2))
                                && "A Venda".equals(tabela.getValueAt(i,3))) presente=true;
                    }
                    if(!presente) throw new AssertionError("Produto novo ausente da tela");
                    Method atualizar=listagemVIEW.class.getDeclaredMethod("listarProdutos");
                    atualizar.setAccessible(true);
                    atualizar.invoke(listagem);
                    atualizar.invoke(listagem);
                    if(tabela.getRowCount()!=primeira.size()) throw new AssertionError("Atualizacao duplicou linhas");
                    TelaCadastroTest.campo(listagem,"btnVoltar",JButton.class).doClick();
                    if(listagem.isDisplayable()) throw new AssertionError("Botao Voltar nao fechou a listagem");
                    System.out.println("PASSOU: navegacao, tabela com todos os produtos, produto novo e atualizacao sem duplicatas.");
                } catch(Throwable erro) {falha.set(erro);}
                finally {
                    if(listagem!=null) listagem.dispose();
                    cadastro.dispose();
                }
            });
            if(falha.get()!=null) throw new AssertionError("Teste da listagem falhou",falha.get());
        } finally {
            if(produto.getId()!=null) {
                try(Connection conn=new conectaDAO().connectDB();
                    PreparedStatement cleanup=conn.prepareStatement("DELETE FROM produtos WHERE id = ? AND nome = ?")) {
                    cleanup.setInt(1,produto.getId());cleanup.setString(2,produto.getNome());cleanup.executeUpdate();
                }
            }
        }
        if(dao.listarProdutos().size()!=antes) throw new AssertionError("Limpeza do teste falhou");
        System.out.println("PASSOU: registros temporarios removidos; quantidade original preservada: "+antes);
        System.exit(0);
    }
}
