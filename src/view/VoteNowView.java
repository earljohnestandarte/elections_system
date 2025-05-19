package view;

import java.awt.*;
import javax.swing.*;

public class VoteNowView extends JFrame {
    public VoteNowView(int electionId) {
        //sample rani, int electionID will be used to specify what election the values will come from
        setTitle("Vote Now - Election ID: " + electionId);
        setSize(400, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JLabel label = new JLabel("You are voting in election ID: " + electionId);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));

        add(label);
        setVisible(true);
    }
}
