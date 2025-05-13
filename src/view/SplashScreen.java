package view;

import javax.swing.*;
import java.awt.*;
import java.util.Timer;
import java.util.TimerTask;

public class SplashScreen extends JFrame {

    public SplashScreen() {
        setTitle("Election App");
        setSize(400, 300);
        setLocationRelativeTo(null); // center the window
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel title = new JLabel("Welcome to the Election App", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        add(title, BorderLayout.CENTER);

        setVisible(true);

        // Delay of 5 seconds (5000 ms) before showing login screen
        new Timer().schedule(new TimerTask() {
            @Override
            public void run() {
                dispose(); // close splash screen
                LoginView frame = new LoginView(); // open login screen
                frame.setVisible(true);
            }
        }, 5000);
    }
}
