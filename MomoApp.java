import javax.swing.SwingUtilities;

/**
 * Main class used to start the MoMo application.
 *
 * The visual screens are all designed in MomoForm.form.
 * MomoForm.java contains the button actions and database calls.
 */
public class MomoApp {

    public static void main(String[] args) {
        // Swing windows should be opened on Swing's event-dispatch thread.
        SwingUtilities.invokeLater(() -> {
            MomoForm form = new MomoForm();
            form.setVisible(true);
        });
    }
}
