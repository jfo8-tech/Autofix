
package autofix;

import view.FuncionariosFrame;
import javax.swing.SwingUtilities;

public class Autofix {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new FuncionariosFrame().setVisible(true);
        });

    }
}