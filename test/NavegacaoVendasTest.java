import java.awt.Window;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.*;

public class NavegacaoVendasTest {
    public static void main(String[] args) throws Exception {
        int quantidade=new ProdutosDAO().listarProdutosVendidos().size();
        AtomicReference<Throwable> falha=new AtomicReference<>();
        SwingUtilities.invokeAndWait(()->{
            listagemVIEW listagem=new listagemVIEW();vendasVIEW vendas=null;
            try {
                TelaCadastroTest.campo(listagem,"btnVendas",JButton.class).doClick();
                for(Window window:Window.getWindows()) if(window instanceof vendasVIEW && window.isShowing()) vendas=(vendasVIEW)window;
                if(vendas==null) throw new AssertionError("Consultar Vendas nao abriu a tela");
                JTable tabela=TelaCadastroTest.campo(vendas,"listaVendidos",JTable.class);
                if(tabela.getRowCount()!=quantidade) throw new AssertionError("Vendas incompletas");
                for(int i=0;i<tabela.getRowCount();i++) if(!"Vendido".equals(tabela.getValueAt(i,3))) throw new AssertionError("Status indevido");
                TelaCadastroTest.campo(vendas,"btnVoltar",JButton.class).doClick();
                if(vendas.isDisplayable() || !listagem.isDisplayable()) throw new AssertionError("Retorno incorreto");
                System.out.println("PASSOU: Consultar Vendas abre a tela filtrada; Voltar preserva a listagem.");
            } catch(Throwable erro) {falha.set(erro);}
            finally {if(vendas!=null) vendas.dispose();listagem.dispose();}
        });
        if(falha.get()!=null) throw new AssertionError("Teste de navegacao falhou",falha.get());
        System.exit(0);
    }
}
