import java.util.concurrent.atomic.AtomicReference;
import javax.swing.*;

public class TelaVendasTest {
    public static void main(String[] args) throws Exception {
        int quantidade=new ProdutosDAO().listarProdutosVendidos().size();
        AtomicReference<Throwable> falha=new AtomicReference<>();
        SwingUtilities.invokeAndWait(()->{
            vendasVIEW tela=new vendasVIEW();
            try {
                JTable tabela=TelaCadastroTest.campo(tela,"listaVendidos",JTable.class);
                if(tabela.getColumnCount()!=4 || tabela.getRowCount()!=quantidade) throw new AssertionError("Tabela incompleta");
                for(int i=0;i<tabela.getRowCount();i++) {
                    if(!"Vendido".equals(tabela.getValueAt(i,3))) throw new AssertionError("Produto disponivel na tela de vendas");
                    if(tabela.isCellEditable(i,1)) throw new AssertionError("Tabela deveria ser somente leitura");
                }
                TelaCadastroTest.campo(tela,"btnAtualizar",JButton.class).doClick();
                if(tabela.getRowCount()!=quantidade) throw new AssertionError("Atualizacao duplicou ou omitiu dados");
                TelaCadastroTest.campo(tela,"btnVoltar",JButton.class).doClick();
                if(tela.isDisplayable()) throw new AssertionError("Voltar nao fechou a tela");
                System.out.println("PASSOU: tela de vendas mostra apenas Vendido, atualiza sem duplicatas e permite voltar. Quantidade: "+quantidade);
            } catch(Throwable erro) {falha.set(erro);}
            finally {tela.dispose();}
        });
        if(falha.get()!=null) throw new AssertionError("Teste da tela de vendas falhou",falha.get());
        System.exit(0);
    }
}
