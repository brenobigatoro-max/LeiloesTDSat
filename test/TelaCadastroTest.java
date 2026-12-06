import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
import java.lang.reflect.Field;
import java.sql.*;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.*;

/** Testes dos eventos Swing da propria aplicacao e da persistencia real. */
public class TelaCadastroTest {
    static <T> T campo(Object objeto, String nome, Class<T> tipo) throws Exception {
        Field field=objeto.getClass().getDeclaredField(nome);
        field.setAccessible(true);
        return tipo.cast(field.get(objeto));
    }
    static JOptionPane opcao(Component component) {
        if (component instanceof JOptionPane) return (JOptionPane) component;
        if (component instanceof Container) {
            for (Component child:((Container)component).getComponents()) {
                JOptionPane option=opcao(child);
                if (option!=null) return option;
            }
        }
        return null;
    }
    static void caso(String nome,String valor,String mensagem,int tipo,boolean limpar) throws Exception {
        AtomicReference<Throwable> falha=new AtomicReference<>();
        SwingUtilities.invokeAndWait(()->{
            cadastroVIEW tela=new cadastroVIEW();
            AtomicReference<String> observada=new AtomicReference<>();
            AtomicReference<Integer> tipoObservado=new AtomicReference<>();
            Timer timer=new Timer(80,event->{
                for(Window window:Window.getWindows()) {
                    if(window instanceof JDialog && window.isShowing()) {
                        JOptionPane option=opcao(window);
                        if(option!=null) {
                            observada.set(String.valueOf(option.getMessage()));
                            tipoObservado.set(option.getMessageType());
                            window.dispose();
                        }
                    }
                }
            });
            try {
                campo(tela,"cadastroNome",JTextField.class).setText(nome);
                campo(tela,"cadastroValor",JTextField.class).setText(valor);
                timer.start();
                campo(tela,"btnCadastrar",JButton.class).doClick();
                if(observada.get()==null || !observada.get().startsWith(mensagem)
                        || tipoObservado.get()!=tipo) {
                    throw new AssertionError("Mensagem inesperada: "+observada.get());
                }
                if(limpar && (!campo(tela,"cadastroNome",JTextField.class).getText().isEmpty()
                        || !campo(tela,"cadastroValor",JTextField.class).getText().isEmpty())) {
                    throw new AssertionError("Campos nao foram limpos");
                }
                System.out.println("PASSOU: mensagem Swing - "+observada.get());
            } catch(Throwable erro) {
                falha.set(erro);
            } finally {
                timer.stop();
                tela.dispose();
                for(Window window:Window.getWindows()) window.dispose();
            }
        });
        if(falha.get()!=null) throw new AssertionError("Teste do cadastro falhou",falha.get());
    }
    static int quantidade() throws Exception {
        try(Connection conn=new conectaDAO().connectDB();Statement query=conn.createStatement();
            ResultSet result=query.executeQuery("SELECT COUNT(*) FROM produtos")) {
            result.next();return result.getInt(1);
        }
    }
    static void limpar(String nome) throws Exception {
        try(Connection conn=new conectaDAO().connectDB();
            PreparedStatement statement=conn.prepareStatement("DELETE FROM produtos WHERE nome = ?")) {
            statement.setString(1,nome);statement.executeUpdate();
        }
    }
    public static void main(String[] args) throws Exception {
        String modo=args[0];
        if("sucesso".equals(modo)) {
            String nome="Teste da tela "+UUID.randomUUID();
            int antes=quantidade();
            try {
                caso(nome,"123","Produto cadastrado com sucesso!",JOptionPane.INFORMATION_MESSAGE,true);
                if(quantidade()!=antes+1) throw new AssertionError("Registro nao encontrado no banco");
            } finally { limpar(nome); }
            if(quantidade()!=antes) throw new AssertionError("Limpeza do teste falhou");
            System.out.println("PASSOU: botao Cadastrar gravou no MySQL; campos limpos; registro temporario removido.");
        } else if("falha".equals(modo)) {
            caso("Teste de conexao indisponivel","123","Não foi possível cadastrar",JOptionPane.ERROR_MESSAGE,false);
        } else if("validacao".equals(modo)) {
            int antes=quantidade();
            caso("Produto","","Informe um valor inteiro",JOptionPane.WARNING_MESSAGE,false);
            caso("Produto","abc","Informe um valor inteiro",JOptionPane.WARNING_MESSAGE,false);
            caso("Produto","-1","Informe um valor inteiro",JOptionPane.WARNING_MESSAGE,false);
            caso("Produto","0","Informe um valor inteiro",JOptionPane.WARNING_MESSAGE,false);
            caso("Produto","999999999999","Informe um valor inteiro",JOptionPane.WARNING_MESSAGE,false);
            caso("   ","123","Informe o nome",JOptionPane.WARNING_MESSAGE,false);
            if(quantidade()!=antes) throw new AssertionError("Dados invalidos foram gravados");
            System.out.println("PASSOU: seis entradas invalidas tratadas, sem inclusao de registros.");
        } else throw new IllegalArgumentException("Modo desconhecido");
        System.exit(0);
    }
}
