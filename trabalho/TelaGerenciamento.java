import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import setimaArte.Filme;
import setimaArte.Serie;

public class TelaGerenciamento extends JFrame {
    private String categoria; // "Filme" ou "Série"
    private ArrayList<Filme> filmes;
    private ArrayList<Serie> series;

    private JTextArea areaLista;

    public TelaGerenciamento(TelaInicial telaAnterior, String categoria, ArrayList<Filme> filmes, ArrayList<Serie> series) {
        this.categoria = categoria;
        this.filmes = filmes;
        this.series = series;

        setTitle("Gerenciar " + categoria + "s");
        setSize(600, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Topo: Título + 3 botões de ação
        JPanel painelTopo = new JPanel(new BorderLayout());
        JLabel lblTitulo = new JLabel("Catálogo de " + categoria + "s", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(15, 10, 10, 10));
        painelTopo.add(lblTitulo, BorderLayout.NORTH);

        JPanel painelAcoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton btnCriar = new JButton("Criar");
        JButton btnAlterar = new JButton("Alterar");
        JButton btnDeletar = new JButton("Deletar");

        btnCriar.addActionListener(e -> abrirMenuCriar());
        btnAlterar.addActionListener(e -> abrirMenuAlterar());
        btnDeletar.addActionListener(e -> abrirMenuDeletar());

        painelAcoes.add(btnCriar);
        painelAcoes.add(btnAlterar);
        painelAcoes.add(btnDeletar);
        painelTopo.add(painelAcoes, BorderLayout.CENTER);

        add(painelTopo, BorderLayout.NORTH);

        // Centro: Caixa com scroll listando todas as obras criadas
        areaLista = new JTextArea();
        areaLista.setEditable(false);
        areaLista.setFont(new Font("Monospaced", Font.PLAIN, 13));
        areaLista.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scrollLista = new JScrollPane(areaLista);
        scrollLista.setBorder(BorderFactory.createTitledBorder(categoria + "s Cadastrados"));
        add(scrollLista, BorderLayout.CENTER);

        // Rodapé: Botão Voltar
        JPanel painelRodape = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        JButton btnVoltar = new JButton("← Voltar ao Início");
        btnVoltar.addActionListener(e -> {
            telaAnterior.setVisible(true);
            dispose();
        });
        painelRodape.add(btnVoltar);
        add(painelRodape, BorderLayout.SOUTH);

        atualizarLista();
        setLocationRelativeTo(null);
    }

    // Atualiza o texto da caixa com scroll
    private void atualizarLista() {
        StringBuilder sb = new StringBuilder();
        if (categoria.equals("Filme")) {
            if (filmes.isEmpty()) {
                sb.append("Nenhum filme cadastrado no momento.");
            } else {
                for (int i = 0; i < filmes.size(); i++) {
                    sb.append(i).append(" - ").append(filmes.get(i).getNome()).append("\n");
                }
            }
        } else {
            if (series.isEmpty()) {
                sb.append("Nenhuma série cadastrada no momento.");
            } else {
                for (int i = 0; i < series.size(); i++) {
                    sb.append(i).append(" - ").append(series.get(i).getNome()).append("\n");
                }
            }
        }
        areaLista.setText(sb.toString());
    }

    // ==================== MENU CRIAR ====================
    private void abrirMenuCriar() {
        JDialog dialog = new JDialog(this, "Criar Novo(a) " + categoria, true);
        dialog.setSize(450, 520);
        dialog.setLayout(new BorderLayout(10, 10));

        JTextField[] campos = criarCamposFormulario();
        JPanel painelForm = montarPainelFormulario(campos);

        JButton btnSalvar = new JButton("Salvar " + categoria);
        btnSalvar.addActionListener(e -> {
            if (campos[0].getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "O nome é obrigatório!", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (categoria.equals("Filme")) {
                filmes.add(instanciarFilme(campos));
            } else {
                series.add(instanciarSerie(campos));
            }
            atualizarLista();
            JOptionPane.showMessageDialog(dialog, categoria + " adicionado(a) com sucesso!");
            dialog.dispose();
        });

        JPanel painelBtn = new JPanel(new FlowLayout());
        painelBtn.add(btnSalvar);

        dialog.add(new JScrollPane(painelForm), BorderLayout.CENTER);
        dialog.add(painelBtn, BorderLayout.SOUTH);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // ==================== MENU ALTERAR ====================
    private void abrirMenuAlterar() {
        int tamanho = categoria.equals("Filme") ? filmes.size() : series.size();
        if (tamanho == 0) {
            JOptionPane.showMessageDialog(this, "Não há " + categoria.toLowerCase() + "s cadastrados para alterar.", "Lista Vazia", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(this, "Alterar " + categoria, true);
        dialog.setSize(450, 560);
        dialog.setLayout(new BorderLayout(10, 10));

        // Seletor no topo para escolher qual obra alterar
        JPanel painelSelecao = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        painelSelecao.add(new JLabel("Selecione a obra:"));
        JComboBox<String> cbObras = criarComboObras();
        painelSelecao.add(cbObras);
        dialog.add(painelSelecao, BorderLayout.NORTH);

        JTextField[] campos = criarCamposFormulario();
        JPanel painelForm = montarPainelFormulario(campos);

        JButton btnAtualizar = new JButton("Salvar Alterações");
        btnAtualizar.addActionListener(e -> {
            if (campos[0].getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "O nome da versão atualizada é obrigatório!", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int idx = cbObras.getSelectedIndex();
            if (categoria.equals("Filme")) {
                filmes.set(idx, instanciarFilme(campos));
            } else {
                series.set(idx, instanciarSerie(campos));
            }
            atualizarLista();
            JOptionPane.showMessageDialog(dialog, categoria + " atualizado(a) com sucesso!");
            dialog.dispose();
        });

        JPanel painelBtn = new JPanel(new FlowLayout());
        painelBtn.add(btnAtualizar);

        dialog.add(new JScrollPane(painelForm), BorderLayout.CENTER);
        dialog.add(painelBtn, BorderLayout.SOUTH);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // ==================== MENU DELETAR ====================
    private void abrirMenuDeletar() {
        int tamanho = categoria.equals("Filme") ? filmes.size() : series.size();
        if (tamanho == 0) {
            JOptionPane.showMessageDialog(this, "Não há " + categoria.toLowerCase() + "s cadastrados para deletar.", "Lista Vazia", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(this, "Deletar " + categoria, true);
        dialog.setSize(400, 180);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel painelCentro = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 20));
        painelCentro.add(new JLabel("Escolha para remover:"));
        JComboBox<String> cbObras = criarComboObras();
        painelCentro.add(cbObras);
        dialog.add(painelCentro, BorderLayout.CENTER);

        JButton btnExcluir = new JButton("Confirmar Exclusão");
        btnExcluir.setForeground(Color.RED);
        btnExcluir.addActionListener(e -> {
            int idx = cbObras.getSelectedIndex();
            if (categoria.equals("Filme")) {
                filmes.remove(idx);
            } else {
                series.remove(idx);
            }
            atualizarLista();
            JOptionPane.showMessageDialog(dialog, categoria + " removido(a) do catálogo!");
            dialog.dispose();
        });

        JPanel painelBtn = new JPanel(new FlowLayout());
        painelBtn.add(btnExcluir);
        dialog.add(painelBtn, BorderLayout.SOUTH);

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // ==================== MÉTODOS AUXILIARES ====================
    private JComboBox<String> criarComboObras() {
        JComboBox<String> combo = new JComboBox<>();
        if (categoria.equals("Filme")) {
            for (int i = 0; i < filmes.size(); i++) {
                combo.addItem(i + " - " + filmes.get(i).getNome());
            }
        } else {
            for (int i = 0; i < series.size(); i++) {
                combo.addItem(i + " - " + series.get(i).getNome());
            }
        }
        return combo;
    }

    private JTextField[] criarCamposFormulario() {
        int qtdCampos = categoria.equals("Filme") ? 12 : 11;
        JTextField[] campos = new JTextField[qtdCampos];
        for (int i = 0; i < qtdCampos; i++) {
            campos[i] = new JTextField(15);
        }
        return campos;
    }

    private JPanel montarPainelFormulario(JTextField[] campos) {
        String[] labelsComuns = {
            "Nome:", "Data de Lançamento:", "Sinopse:", "Gêneros:",
            "Classificação Indicativa:", "Nota:", "Criador:", "Orçamento:"
        };
        String[] labelsEspecificos = categoria.equals("Filme")
            ? new String[]{"Diretor(es):", "Produtora(s):", "Roteirista(s):", "Duração:"}
            : new String[]{"Nº de Temporadas:", "Nº de Episódios:", "Data de Encerramento:"};

        JPanel painel = new JPanel(new GridLayout(campos.length, 2, 8, 8));
        painel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        for (int i = 0; i < labelsComuns.length; i++) {
            painel.add(new JLabel(labelsComuns[i]));
            painel.add(campos[i]);
        }
        for (int i = 0; i < labelsEspecificos.length; i++) {
            painel.add(new JLabel(labelsEspecificos[i]));
            painel.add(campos[labelsComuns.length + i]);
        }
        return painel;
    }

    private Filme instanciarFilme(JTextField[] c) {
        return new Filme(
            c[0].getText(), c[1].getText(), c[2].getText(), c[3].getText(),
            c[4].getText(), c[5].getText(), c[6].getText(), c[7].getText(),
            c[8].getText(), c[9].getText(), c[10].getText(), c[11].getText()
        );
    }

    private Serie instanciarSerie(JTextField[] c) {
        return new Serie(
            c[0].getText(), c[1].getText(), c[2].getText(), c[3].getText(),
            c[4].getText(), c[5].getText(), c[6].getText(), c[7].getText(),
            c[8].getText(), c[9].getText(), c[10].getText()
        );
    }
}