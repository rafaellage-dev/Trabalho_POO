import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import setimaArte.Filme;
import setimaArte.Serie;

public class TelaInicial extends JFrame {
    private ArrayList<Filme> filmes;
    private ArrayList<Serie> series;

    public TelaInicial(ArrayList<Filme> filmes, ArrayList<Serie> series) {
        this.filmes = filmes;
        this.series = series;

        setTitle("Catálogo Sétima Arte");
        setSize(500, 260);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(15, 15));

        // Texto explicativo no centro
        JLabel lblExplicacao = new JLabel(
            "<html><div style='text-align: center;'>"
            + "<h2>Bem-vindo ao Catálogo de Obras</h2>"
            + "<p>Gerencie seu acervo audiovisual de forma simples.<br>"
            + "Escolha abaixo se deseja cadastrar, editar ou remover <b>Filmes</b> ou <b>Séries</b>.</p>"
            + "</div></html>",
            SwingConstants.CENTER
        );
        lblExplicacao.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        add(lblExplicacao, BorderLayout.CENTER);

        // Painel com as 2 opções iniciais
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 20));
        JButton btnFilmes = new JButton("Gerenciar Filmes");
        JButton btnSeries = new JButton("Gerenciar Séries");

        btnFilmes.setPreferredSize(new Dimension(160, 40));
        btnSeries.setPreferredSize(new Dimension(160, 40));

        btnFilmes.addActionListener(e -> abrirGerenciamento("Filme"));
        btnSeries.addActionListener(e -> abrirGerenciamento("Série"));

        painelBotoes.add(btnFilmes);
        painelBotoes.add(btnSeries);
        add(painelBotoes, BorderLayout.SOUTH);

        setLocationRelativeTo(null);
    }

    private void abrirGerenciamento(String categoria) {
        TelaGerenciamento tela = new TelaGerenciamento(this, categoria, filmes, series);
        tela.setVisible(true);
        this.setVisible(false); // Esconde a tela inicial enquanto gerencia a categoria
    }
}