package ui;

import common.domain.Korisnik;
import common.dto.LoginDTO;
import common.exceptions.ConnectionException;
import controller.Controller;

import javax.swing.*;
import java.awt.Window;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class LoginForm {
    private JPanel mainPanel;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginBtn;
    private JDialog parent;
    private JFrame owner;
    private Consumer<Korisnik> onSuccess;

    public LoginForm(JFrame owner, Consumer<Korisnik> onSuccess) {
        this.owner = owner;
        this.onSuccess = onSuccess;
        loginBtn.addActionListener(e -> prijaviSe());
    }

    public void init() {
        parent = new JDialog(owner, "Prijava na sistem", true);

        parent.setContentPane(mainPanel);
        parent.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        parent.getRootPane().setDefaultButton(loginBtn);
        parent.setSize(500, 200);
        parent.setLocationRelativeTo(parent.getOwner());
        parent.setVisible(true);
    }

    private void prijaviSe() {
        String username = usernameField.getText().strip();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isBlank()) {
            JOptionPane.showMessageDialog(parent, "Popunite sva polja.", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }

        loginBtn.setEnabled(false);
        parent.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        new LoginWorker(new LoginDTO(username, password)).execute();
    }

    private class LoginWorker extends SwingWorker<Korisnik, Void> {
        private final LoginDTO data;

        private LoginWorker(LoginDTO data) {
            this.data = data;
        }

        @Override
        protected Korisnik doInBackground() throws ConnectionException {
            return Controller.INSTANCE.login(data);
        }

        @Override
        protected void done() {
            try {
                onSuccess.accept(get());
                parent.dispose();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (ExecutionException e) {
                if (e.getCause() instanceof ConnectionException) {
                    JOptionPane.showMessageDialog(parent, "Prekinuta je veza sa serverom.",
                            "Greška", JOptionPane.ERROR_MESSAGE);
                    for (Window window : Window.getWindows()) window.dispose();
                } else {
                    String poruka = e.getCause() instanceof IllegalArgumentException
                            ? e.getCause().getMessage() : "Došlo je do greške pri prijavi na sistem.";
                    JOptionPane.showMessageDialog(parent, poruka, "Greška", JOptionPane.ERROR_MESSAGE);
                }
            } finally {
                passwordField.setText("");
                loginBtn.setEnabled(true);
                parent.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            }
        }
    }
}
