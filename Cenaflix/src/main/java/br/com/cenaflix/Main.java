package br.com.cenaflix;

import br.com.cenaflix.view.CadastroFilmeForm;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Ponto de entrada da aplicação desktop Cenaflix. */
public final class Main {
    private Main() { }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ex) { /* O visual padrão Swing permanece disponível. */ }
            new CadastroFilmeForm().setVisible(true);
        });
    }
}
