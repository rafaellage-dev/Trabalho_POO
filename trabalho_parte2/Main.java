// Alunos : Antonio de Sousa e Silva Cunha - RA : 22608943; Rafael Nogueira Lage - RA : 22602383 

import javax.swing.SwingUtilities;

public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
        new TelaGerenciamento("Filme").setVisible(true);
    });
}