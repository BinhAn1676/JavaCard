import com.hotel.dialog.LoginDialog;
import com.hotel.frame.HotelManagerCardFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            HotelManagerCardFrame app = new HotelManagerCardFrame();
            LoginDialog loginDialog = new LoginDialog(app);
            loginDialog.setVisible(true);

            if (loginDialog.isLoginSuccessful()) {
                app.setUserRole(loginDialog.isAdmin());
                app.setVisible(true);

            } else {
                System.exit(0);
            }
        });
    }
}
