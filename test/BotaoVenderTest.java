import java.awt.Window;
import java.sql.*;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.*;

public class BotaoVenderTest {
    static void clicar(String id,String mensagem,int tipo,Integer idVendido) throws Exception {
        AtomicReference<Throwable> falha=new AtomicReference<>();
        SwingUtilities.invokeAndWait(()->{
            listagemVIEW tela=new listagemVIEW();
            AtomicReference<String> observada=new AtomicReference<>();
            AtomicReference<Integer> tipoObservado=new AtomicReference<>();
            Timer timer=new Timer(80,event->{
                for(Window window:Window.getWindows()) if(window instanceof JDialog && window.isShowing()) {
                    JOptionPane option=TelaCadastroTest.opcao(window);
                    if(option!=null) {observada.set(String.valueOf(option.getMessage()));tipoObservado.set(option.getMessageType());window.dispose();}
                }
            });
            try {
                JTextPane campo=TelaCadastroTest.campo(tela,"id_produto_venda",JTextPane.class);
                campo.setText(id);timer.start();
                TelaCadastroTest.campo(tela,"btnVender",JButton.class).doClick();
                if(observada.get()==null || !observada.get().startsWith(mensagem) || tipoObservado.get()!=tipo) throw new AssertionError("Mensagem de venda incorreta: "+observada.get());
                if(idVendido!=null) {
                    boolean atualizado=false;JTable tabela=TelaCadastroTest.campo(tela,"listaProdutos",JTable.class);
                    for(int row=0;row<tabela.getRowCount();row++) {
                        if(idVendido.equals(tabela.getValueAt(row,0)) && "Vendido".equals(tabela.getValueAt(row,3))) atualizado=true;
                    }
                    if(!atualizado || !campo.getText().isEmpty()) throw new AssertionError("Tabela ou campo ID nao atualizado");
                }
                System.out.println("PASSOU: botao Vender - "+observada.get());
            } catch(Throwable erro) {falha.set(erro);}
            finally {timer.stop();tela.dispose();for(Window window:Window.getWindows()) window.dispose();}
        });
        if(falha.get()!=null) throw new AssertionError("Teste do botao Vender falhou",falha.get());
    }
    public static void main(String[] args) throws Exception {
        ProdutosDAO dao=new ProdutosDAO();ProdutosDTO produto=new ProdutosDTO();
        produto.setNome("Teste botao Vender "+UUID.randomUUID());produto.setValor(987);produto.setStatus("A Venda");
        try {
            dao.cadastrarProduto(produto);
            clicar(String.valueOf(produto.getId()),"Produto vendido com sucesso!",JOptionPane.INFORMATION_MESSAGE,produto.getId());
            clicar(String.valueOf(produto.getId()),"Produto não encontrado ou já vendido",JOptionPane.WARNING_MESSAGE,null);
            clicar(String.valueOf(Integer.MAX_VALUE),"Produto não encontrado ou já vendido",JOptionPane.WARNING_MESSAGE,null);
            for(String invalido:new String[]{"","abc","0","-1"}) clicar(invalido,"Informe um ID inteiro",JOptionPane.WARNING_MESSAGE,null);
            ProdutosDTO persistido=dao.listarProdutos().stream().filter(p->p.getId().equals(produto.getId())).findFirst().orElseThrow();
            if(!"Vendido".equals(persistido.getStatus())) throw new AssertionError("Venda nao persistiu");
        } finally {
            if(produto.getId()!=null) try(Connection conn=new conectaDAO().connectDB();PreparedStatement cleanup=conn.prepareStatement("DELETE FROM produtos WHERE id = ? AND nome = ?")) {
                cleanup.setInt(1,produto.getId());cleanup.setString(2,produto.getNome());cleanup.executeUpdate();
            }
        }
        System.out.println("PASSOU: venda pela interface persistida e registro temporario removido.");System.exit(0);
    }
}
