package setimaArte;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.util.Locale;
import java.nio.charset.StandardCharsets;

public abstract class Dados  {
    public void criarFilme() {
        String nome = "";
        String dataL = "";
        String sinopse = "";
        String generos = "";
        String classificacao = "";
        String nota = "";
        String criador = "";
        String orcamento = "";
        String diretor = "";
        String produtora = "";
        String roteiristas = "";
        String duracao = "";    
        // 2. JSON modo sobrescrita/ultima venda (append falso)
        // Montar a estrutura com format e aspas triplas
        String json = """
                {
                  "Nome": "%s",
                  "Data de lançamento": "%s",                  
                  "Sinopse": "%s",                  
                  "Gêneros": "%s",                  
                  "Classificação": "%s",                  
                  "Nota ": "%s",                  
                  "Criador(s)": "%s",                  
                  "Orçamento": "%s",                  
                  "Diretor(s)": "%s",                  
                  "Produtora": "%s",                  
                  "Roteirista(s)": "%s",                  
                  "Duração": "%s"  
                }
                """;

        String json_format = String.format(Locale.US, json, nome, dataL, sinopse, generos, classificacao, nota, criador, orcamento, diretor, produtora, roteiristas, duracao);

        try (
            FileWriter fw = new FileWriter("filmes.json", StandardCharsets.UTF_8, true);
            PrintWriter out = new PrintWriter(fw)
        ) {
            out.print(json_format);
            System.out.println("Arquivo JSON gerado com sucesso!");
        } catch (IOException e) {
            System.out.println("Erro ao gerar o JSON: " + e.getMessage());
        } 
    }

    public void deletarFilme() {

    }
    public void atualizarFilme(){

    }
    public void mostrarFilme(){

    }
    public void criarSerie(){

    }
    public void atualizarSerie(){

    }
    public void deletarSerie(){

    }
    public void mostrarSerie(){

    }
}
  