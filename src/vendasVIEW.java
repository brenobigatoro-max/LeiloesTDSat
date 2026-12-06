import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.KeyEvent;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Consulta dos produtos que ja foram vendidos. */
public class vendasVIEW extends JFrame {
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Nome", "Valor", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable listaVendidos = new JTable(model);
    private final JLabel quantidadeVendidos = new JLabel();
    private final JButton btnAtualizar = new JButton("Atualizar");
    private final JButton btnVoltar = new JButton("Voltar");

    public vendasVIEW() {
        super("LeiloesTDSat — Vendas");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel conteudo = new JPanel(new BorderLayout(0, 16));
        conteudo.setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));
        JPanel cabecalho = new JPanel(new BorderLayout(0, 8));
        JLabel titulo = new JLabel("Produtos Vendidos");
        titulo.setFont(new Font("Lucida Fax", Font.PLAIN, 18));
        cabecalho.add(titulo, BorderLayout.NORTH);
        cabecalho.add(new JLabel("Somente produtos com status Vendido."), BorderLayout.CENTER);
        cabecalho.add(quantidadeVendidos, BorderLayout.SOUTH);
        conteudo.add(cabecalho, BorderLayout.NORTH);

        listaVendidos.setAutoCreateRowSorter(true);
        listaVendidos.setFillsViewportHeight(true);
        listaVendidos.setRowHeight(24);
        listaVendidos.getAccessibleContext().setAccessibleName("Produtos vendidos");
        conteudo.add(new JScrollPane(listaVendidos), BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnAtualizar.setMnemonic(KeyEvent.VK_A);
        btnAtualizar.addActionListener(event -> atualizarProdutos());
        btnVoltar.setMnemonic(KeyEvent.VK_V);
        btnVoltar.addActionListener(event -> dispose());
        botoes.add(btnAtualizar);
        botoes.add(btnVoltar);
        conteudo.add(botoes, BorderLayout.SOUTH);
        setContentPane(conteudo);
        setMinimumSize(new Dimension(540, 340));
        setSize(620, 430);
        setLocationRelativeTo(null);
        atualizarProdutos();
    }

    private void atualizarProdutos() {
        try {
            model.setRowCount(0);
            for (ProdutosDTO produto : new ProdutosDAO().listarProdutosVendidos()) {
                model.addRow(new Object[]{produto.getId(), produto.getNome(), produto.getValor(), produto.getStatus()});
            }
            quantidadeVendidos.setText(model.getRowCount() + " produto(s) vendido(s)");
        } catch (IllegalStateException erro) {
            quantidadeVendidos.setText("Consulta indisponível.");
            JOptionPane.showMessageDialog(this,
                    "Não foi possível carregar as vendas. Verifique a conexão com o MySQL.",
                    "Erro na consulta", JOptionPane.ERROR_MESSAGE);
        }
    }
}
