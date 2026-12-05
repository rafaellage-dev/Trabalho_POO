import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TelaGerenciamento extends JFrame {
    private static final String ARQUIVO_FILMES = "filmes.json";
    private static final String ARQUIVO_SERIES = "series.json";

    private static final String[] CHAVES_FILME = {
        "nome", "dataLancamento", "sinopse", "generos",
        "classificacaoIndicativa", "nota", "criador", "orcamento",
        "diretores", "produtoras", "roteiristas", "duracao"
    };

    private static final String[] LABELS_FILME = {
        "Nome:", "Data de Lançamento:", "Sinopse:", "Gêneros:",
        "Classificação Indicativa:", "Nota:", "Criador:", "Orçamento:",
        "Diretor(es):", "Produtora(s):", "Roteirista(s):", "Duração:"
    };

    private static final String[] CHAVES_SERIE = {
        "nome", "dataLancamento", "sinopse", "generos",
        "classificacaoIndicativa", "nota", "criador", "orcamento",
        "temporadas", "episodios", "dataEncerramento"
    };

    private static final String[] LABELS_SERIE = {
        "Nome:", "Data de Lançamento:", "Sinopse:", "Gêneros:",
        "Classificação Indicativa:", "Nota:", "Criador:", "Orçamento:",
        "Nº de Temporadas:", "Nº de Episódios:", "Data de Encerramento:"
    };

    private String categoria; // "Filme" ou "Série"
    private ArrayList<String[]> listaFilmes;
    private ArrayList<String[]> listaSeries;

    private JLabel lblTitulo;
    private JTextArea areaLista;
    private JScrollPane scrollLista;
    private JButton btnTrocarCategoria;

    public TelaGerenciamento(String categoriaInicial) {
        this.categoria = categoriaInicial;
        this.listaFilmes = new ArrayList<>();
        this.listaSeries = new ArrayList<>();

        carregarJson(ARQUIVO_FILMES, CHAVES_FILME, listaFilmes);
        carregarJson(ARQUIVO_SERIES, CHAVES_SERIE, listaSeries);

        setSize(620, 440);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Topo: Título + 4 botões de ação
        JPanel painelTopo = new JPanel(new BorderLayout());
        lblTitulo = new JLabel("", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(15, 10, 10, 10));
        painelTopo.add(lblTitulo, BorderLayout.NORTH);

        JPanel painelAcoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton btnCriar = new JButton("Criar");
        JButton btnVisualizar = new JButton("Visualizar");
        JButton btnAlterar = new JButton("Alterar");
        JButton btnDeletar = new JButton("Deletar");

        btnCriar.addActionListener(e -> abrirMenuCriar());
        btnVisualizar.addActionListener(e -> abrirMenuVisualizar());
        btnAlterar.addActionListener(e -> abrirMenuAlterar());
        btnDeletar.addActionListener(e -> abrirMenuDeletar());

        painelAcoes.add(btnCriar);
        painelAcoes.add(btnVisualizar);
        painelAcoes.add(btnAlterar);
        painelAcoes.add(btnDeletar);
        painelTopo.add(painelAcoes, BorderLayout.CENTER);

        add(painelTopo, BorderLayout.NORTH);

        // Centro: Caixa com scroll listando todos os itens cadastrados
        areaLista = new JTextArea();
        areaLista.setEditable(false);
        areaLista.setFont(new Font("Monospaced", Font.PLAIN, 13));
        areaLista.setMargin(new Insets(10, 10, 10, 10));

        scrollLista = new JScrollPane(areaLista);
        add(scrollLista, BorderLayout.CENTER);

        // Rodapé: Botão para alternar entre Filmes e Séries
        JPanel painelRodape = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        btnTrocarCategoria = new JButton();
        btnTrocarCategoria.addActionListener(e -> {
            this.categoria = this.categoria.equals("Filme") ? "Série" : "Filme";
            atualizarInterface();
        });
        painelRodape.add(btnTrocarCategoria);
        add(painelRodape, BorderLayout.SOUTH);

        atualizarInterface();
        setLocationRelativeTo(null);
    }

    private ArrayList<String[]> getListaAtual() {
        return categoria.equals("Filme") ? listaFilmes : listaSeries;
    }

    private String[] getChavesAtuais() {
        return categoria.equals("Filme") ? CHAVES_FILME : CHAVES_SERIE;
    }

    private String[] getLabelsAtuais() {
        return categoria.equals("Filme") ? LABELS_FILME : LABELS_SERIE;
    }

    private String getArquivoAtual() {
        return categoria.equals("Filme") ? ARQUIVO_FILMES : ARQUIVO_SERIES;
    }

    private void atualizarInterface() {
        setTitle("Gerenciar " + categoria + "s");
        lblTitulo.setText("Catálogo de " + categoria + "s");
        scrollLista.setBorder(BorderFactory.createTitledBorder(categoria + "s Cadastrados"));
        btnTrocarCategoria.setText(categoria.equals("Filme") ? "Ir para Séries →" : "Ir para Filmes →");
        atualizarLista();
    }

    // Atualiza o texto da caixa com scroll
    private void atualizarLista() {
        ArrayList<String[]> lista = getListaAtual();
        StringBuilder sb = new StringBuilder();
        if (lista.isEmpty()) {
            sb.append(categoria.equals("Filme")
                ? "Nenhum filme cadastrado no momento."
                : "Nenhuma série cadastrada no momento.");
        } else {
            for (int i = 0; i < lista.size(); i++) {
                sb.append(i).append(" - ").append(lista.get(i)[0]).append("\n");
            }
        }
        areaLista.setText(sb.toString());
    }

    // ==================== MENU CRIAR ====================
    private void abrirMenuCriar() {
        JDialog dialog = new JDialog(this, "Criar Novo(a) " + categoria, true);
        dialog.setSize(520, 620);
        dialog.setLayout(new BorderLayout(10, 10));

        JTextComponent[] campos = criarCamposFormulario(true);
        JPanel painelForm = montarPainelFormulario(campos);

        JButton btnSalvar = new JButton("Salvar " + categoria);
        btnSalvar.addActionListener(e -> {
            if (campos[0].getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "O nome é obrigatório!", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            getListaAtual().add(lerCampos(campos));
            salvarJson(getArquivoAtual(), getChavesAtuais(), getListaAtual());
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

    // ==================== MENU VISUALIZAR ====================
    private void abrirMenuVisualizar() {
        if (getListaAtual().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Não há " + categoria.toLowerCase() + "s cadastrados para visualizar.", "Lista Vazia", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(this, "Visualizar " + categoria, true);
        dialog.setSize(520, 650);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel painelSelecao = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        painelSelecao.add(new JLabel("Selecione:"));
        JComboBox<String> cbItens = criarComboItens();
        painelSelecao.add(cbItens);
        dialog.add(painelSelecao, BorderLayout.NORTH);

        JTextComponent[] campos = criarCamposFormulario(false);
        JPanel painelForm = montarPainelFormulario(campos);

        preencherCampos(campos, cbItens.getSelectedIndex());
        cbItens.addActionListener(e -> preencherCampos(campos, cbItens.getSelectedIndex()));

        JButton btnFechar = new JButton("Fechar");
        btnFechar.addActionListener(e -> dialog.dispose());

        JPanel painelBtn = new JPanel(new FlowLayout());
        painelBtn.add(btnFechar);

        dialog.add(new JScrollPane(painelForm), BorderLayout.CENTER);
        dialog.add(painelBtn, BorderLayout.SOUTH);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // ==================== MENU ALTERAR ====================
    private void abrirMenuAlterar() {
        if (getListaAtual().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Não há " + categoria.toLowerCase() + "s cadastrados para alterar.", "Lista Vazia", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(this, "Alterar " + categoria, true);
        dialog.setSize(520, 650);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel painelSelecao = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        painelSelecao.add(new JLabel("Selecione:"));
        JComboBox<String> cbItens = criarComboItens();
        painelSelecao.add(cbItens);
        dialog.add(painelSelecao, BorderLayout.NORTH);

        JTextComponent[] campos = criarCamposFormulario(true);
        JPanel painelForm = montarPainelFormulario(campos);

        preencherCampos(campos, cbItens.getSelectedIndex());
        cbItens.addActionListener(e -> preencherCampos(campos, cbItens.getSelectedIndex()));

        JButton btnAtualizar = new JButton("Salvar Alterações");
        btnAtualizar.addActionListener(e -> {
            if (campos[0].getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "O nome da versão atualizada é obrigatório!", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int idx = cbItens.getSelectedIndex();
            getListaAtual().set(idx, lerCampos(campos));
            salvarJson(getArquivoAtual(), getChavesAtuais(), getListaAtual());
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
        if (getListaAtual().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Não há " + categoria.toLowerCase() + "s cadastrados para deletar.", "Lista Vazia", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(this, "Deletar " + categoria, true);
        dialog.setSize(400, 180);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel painelCentro = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 20));
        painelCentro.add(new JLabel("Escolha para remover:"));
        JComboBox<String> cbItens = criarComboItens();
        painelCentro.add(cbItens);
        dialog.add(painelCentro, BorderLayout.CENTER);

        JButton btnExcluir = new JButton("Confirmar Exclusão");
        btnExcluir.setForeground(Color.RED);
        btnExcluir.addActionListener(e -> {
            int idx = cbItens.getSelectedIndex();
            getListaAtual().remove(idx);
            salvarJson(getArquivoAtual(), getChavesAtuais(), getListaAtual());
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

    // ==================== MÉTODOS AUXILIARES DE INTERFACE ====================
    private JComboBox<String> criarComboItens() {
        JComboBox<String> combo = new JComboBox<>();
        ArrayList<String[]> lista = getListaAtual();
        for (int i = 0; i < lista.size(); i++) {
            combo.addItem(i + " - " + lista.get(i)[0]);
        }
        return combo;
    }

    private JTextComponent[] criarCamposFormulario(boolean editavel) {
        int qtdCampos = getChavesAtuais().length;
        JTextComponent[] campos = new JTextComponent[qtdCampos];

        for (int i = 0; i < qtdCampos; i++) {
            if (i == 2) {
                // Sinopse: 1 linha padrão + 7 linhas extras = 8 linhas
                JTextArea areaSinopse = new JTextArea(8, 22);
                areaSinopse.setLineWrap(true);
                areaSinopse.setWrapStyleWord(true);
                campos[i] = areaSinopse;
            } else if (i == 3) {
                // Gêneros: 1 linha padrão + 2 linhas extras = 3 linhas
                JTextArea areaGeneros = new JTextArea(3, 22);
                areaGeneros.setLineWrap(true);
                areaGeneros.setWrapStyleWord(true);
                campos[i] = areaGeneros;
            } else {
                campos[i] = new JTextField(22);
            }
            campos[i].setEditable(editavel);
            if (!editavel) {
                campos[i].setBackground(new Color(240, 240, 240));
            }
        }
        return campos;
    }

    private JPanel montarPainelFormulario(JTextComponent[] campos) {
        String[] labels = getLabelsAtuais();

        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        for (int i = 0; i < campos.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.weightx = 0.0;
            gbc.anchor = GridBagConstraints.NORTHWEST;
            painel.add(new JLabel(labels[i]), gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            if (campos[i] instanceof JTextArea) {
                painel.add(new JScrollPane(campos[i]), gbc);
            } else {
                painel.add(campos[i], gbc);
            }
        }
        return painel;
    }

    private void preencherCampos(JTextComponent[] campos, int idx) {
        ArrayList<String[]> lista = getListaAtual();
        if (idx < 0 || idx >= lista.size()) return;

        String[] dados = lista.get(idx);
        for (int i = 0; i < campos.length; i++) {
            campos[i].setText(i < dados.length ? dados[i] : "");
        }

        campos[2].setCaretPosition(0);
        campos[3].setCaretPosition(0);
    }

    private String[] lerCampos(JTextComponent[] campos) {
        String[] dados = new String[campos.length];
        for (int i = 0; i < campos.length; i++) {
            dados[i] = campos[i].getText();
        }
        return dados;
    }

    // ==================== PERSISTÊNCIA EM JSON ====================
    private void salvarJson(String nomeArquivo, String[] chaves, ArrayList<String[]> lista) {
        StringBuilder sb = new StringBuilder("[\n");

        for (int i = 0; i < lista.size(); i++) {
            String[] item = lista.get(i);
            sb.append("  {\n");
            for (int j = 0; j < chaves.length; j++) {
                String valor = (j < item.length && item[j] != null) ? item[j] : "";
                sb.append("    \"").append(chaves[j]).append("\": \"")
                  .append(escaparJson(valor)).append("\"")
                  .append(j < chaves.length - 1 ? "," : "").append("\n");
            }
            sb.append("  }").append(i < lista.size() - 1 ? "," : "").append("\n");
        }
        sb.append("]");

        try {
            Files.write(Paths.get(nomeArquivo), sb.toString().getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar " + nomeArquivo + ": " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarJson(String nomeArquivo, String[] chaves, ArrayList<String[]> lista) {
        Path path = Paths.get(nomeArquivo);
        if (!Files.exists(path)) return;

        try {
            String json = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
            if (json.trim().isEmpty()) return;

            Matcher matcherObj = Pattern.compile("\\{(.*?)\\}", Pattern.DOTALL).matcher(json);
            while (matcherObj.find()) {
                String bloco = matcherObj.group(1);
                String[] item = new String[chaves.length];
                for (int i = 0; i < chaves.length; i++) {
                    item[i] = extrairCampo(bloco, chaves[i]);
                }
                lista.add(item);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar " + nomeArquivo + ": " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String escaparJson(String texto) {
        if (texto == null) return "";
        return texto
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t");
    }

    private String desescaparJson(String texto) {
        if (texto == null) return "";
        return texto
            .replace("\\n", "\n")
            .replace("\\r", "\r")
            .replace("\\t", "\t")
            .replace("\\\"", "\"")
            .replace("\\\\", "\\");
    }

    private String extrairCampo(String blocoJson, String chave) {
        Pattern pattern = Pattern.compile("\"" + chave + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
        Matcher matcher = pattern.matcher(blocoJson);
        return matcher.find() ? desescaparJson(matcher.group(1)) : "";
    }

    // ==================== MAIN ====================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new TelaGerenciamento("Filme").setVisible(true);
        });
    }
}