package view;

import data.LostFoundData;
import model.Account;
import model.Admin;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Dialog login. Ada dua mode:
 * - asAdmin = true  : Login Admin (hanya akun admin yang diterima)
 * - asAdmin = false : Login Mahasiswa / SSO UNS (hanya akun mahasiswa yang diterima)
 */
public class LoginDialog extends JDialog {
    private final LostFoundData data;
    private final boolean asAdmin;
    private final JTextField txtUser = new JTextField(20);
    private final JPasswordField txtPass = new JPasswordField(20);
    private Account result = null;

    private LoginDialog(Frame owner, LostFoundData data, boolean asAdmin) {
        super(owner, asAdmin ? "Login Admin" : "Login Mahasiswa", true);   // modal: jendela lain menunggu
        this.data = data;
        this.asAdmin = asAdmin;

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(22, 26, 18, 26));

        String title = asAdmin ? "Login Admin" : "Login Mahasiswa";
        root.add(Theme.pageHeader(title, ""), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));
        form.setOpaque(false);
        form.add(Theme.label(asAdmin ? "Username Admin" : "NIM"));
        form.add(txtUser);
        form.add(Theme.label("Password"));
        form.add(txtPass);
        root.add(form, BorderLayout.CENTER);     // ← baris ini yang hilang

        JButton btnCancel = Theme.button("Batal", Theme.TEXT_MUTED);
        JButton btnLogin = Theme.button("Login", Theme.BLUE);
        btnCancel.addActionListener(e -> dispose());
        btnLogin.addActionListener(e -> doLogin());
        txtPass.addActionListener(e -> doLogin());   // tekan Enter = login

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(btnCancel);
        buttons.add(btnLogin);
        root.add(buttons, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(btnLogin);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void doLogin() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi.",
                    "Login gagal", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Account acc = data.login(user, pass);
        if (acc == null) {
            JOptionPane.showMessageDialog(this, "Username atau password salah.",
                    "Login gagal", JOptionPane.ERROR_MESSAGE);
            txtPass.setText("");
            return;
        }

        // ---------- Validasi peran: pintu masuk harus sesuai jenis akun ----------
        String roleError = checkRole(acc, asAdmin);
        if (roleError != null) {
            JOptionPane.showMessageDialog(this, roleError, "PERHATIAN",
                    JOptionPane.WARNING_MESSAGE);
            txtUser.setText("");
            txtPass.setText("");
            txtUser.requestFocus();
            return;                    // dialog tetap terbuka, pengguna bisa mencoba lagi
        }

        result = acc;
        dispose();
    }

    /**
     * Mengecek apakah jenis akun cocok dengan tombol login yang dipakai.
     * @return pesan peringatan jika salah, atau null jika cocok
     */
    static String checkRole(Account acc, boolean asAdmin) {
        boolean isAdmin = acc instanceof Admin;
        if (asAdmin && !isAdmin) {
            return "Anda salah akun untuk login. \n"
                    + "Akun ini adalah akun mahasiswa.\n";
        }
        if (!asAdmin && isAdmin) {
            return "Anda salah akun untuk login. \n"
                    +"Akun ini adalah akun admin.\n";
        }
        return null;
    }

    /**
     * Menampilkan dialog dan mengembalikan akun yang berhasil login, atau null jika batal.
     * @param asAdmin true = Login Admin, false = Login Mahasiswa
     */
    public static Account showDialog(Frame owner, LostFoundData data, boolean asAdmin) {
        LoginDialog dialog = new LoginDialog(owner, data, asAdmin);
        dialog.setVisible(true);   // berhenti di sini sampai dialog ditutup
        return dialog.result;
    }
}
