import javax.swing.JFrame;

public class App {
    public static void main(String[] args) {
        int boardWidth = 360;
        int boardHeight = 640;

        JFrame frame = new JFrame("Rescue Dear");
        frame.setSize(boardWidth, boardHeight);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        RescueDear rescueDear = new RescueDear(boardWidth, boardHeight);
        frame.add(rescueDear);
        frame.pack();
        rescueDear.requestFocus();
        frame.setVisible(true);
    }
}
