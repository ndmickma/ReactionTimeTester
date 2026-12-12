import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import java.util.ArrayList;

public class ReactionTimeTester extends JFrame {

    private static final int TOTAL_ROUNDS = 5;

    private JPanel clickPanel;
    private JLabel messageLabel;
    private JLabel statsLabel;

    private Timer waitTimer;
    private Random random = new Random();

    //possible states "IDLE" , "WAITING", "READY", "FINISHED"
    private String state = "IDLE";
    private long greenStartTime;

    private ArrayList<Long> times = new ArrayList<>();
    private long bestTime = Long.MAX_VALUE;

    public ReactionTimeTester() {
        setTitle("Reaction Time Tester");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        //top stats bar
        statsLabel = new JLabel("Round: 0 / " + TOTAL_ROUNDS + " | Best: -- ms | Avg: -- ms", SwingConstants.CENTER);
        statsLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        statsLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10 , 10));
        add(statsLabel, BorderLayout.NORTH);

        //main clickable area
        clickPanel = new JPanel(new GridBagLayout());
        clickPanel.setBackground(new Color(230, 230, 230));

        messageLabel = new JLabel("Click anywhere to start", SwingConstants.CENTER);
        messageLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        clickPanel.add(messageLabel);

        clickPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleClick();
            }
        });

        add(clickPanel, BorderLayout.CENTER);
    }

    private void handleClick() {
        if(state.equals("IDLE")) {
            startRound();
        }
        else if(state.equals("WAITING")) {
            //clicked while screen was still red
            if(waitTimer != null) {
                waitTimer.stop();
            }
            state = "IDLE";
            clickPanel.setBackground(new Color(255, 220, 130));
            messageLabel.setForeground(Color.BLACK);
            messageLabel.setText("Too early! Click to try again.");
        }
        else if(state.equals("READY")) {
            //clicked after screen turned green
            long reactionTime = System.currentTimeMillis() - greenStartTime;
            times.add(reactionTime);

            if(reactionTime < bestTime) {
                bestTime = reactionTime;
            }

            updateStatsLabel();

            if(times.size() >= TOTAL_ROUNDS) {
                state = "FINISHED";
                clickPanel.setBackground(new Color(230, 230, 230));
                messageLabel.setForeground(Color.BLACK);
                messageLabel.setText("Done! Avg: " + getAverage() + " ms (Click to restart)");
            }
            else {
                state = "IDLE";
                clickPanel.setBackground(new Color(230, 230, 230));
                messageLabel.setForeground(Color.BLACK);
                messageLabel.setText(reactionTime + " ms - Click for next round");
            }
        }
        else if(state.equals("FINISHED")) {
            //reset everythiing for a new 5 round session
            times.clear();
            bestTime = Long.MAX_VALUE;
            updateStatsLabel();
            startRound();
        }
    }

    private void startRound() {
        state = "WAITING";
        clickPanel.setBackground(new Color(210, 60, 60)); //red
        messageLabel.setForeground(Color.WHITE);
        messageLabel.setText("Wait for green...");

        //random delay between 2000ms and 5000ms
        int delay = 2000 + random.nextInt(3001);

        waitTimer = new Timer(delay, e -> {
            state = "READY";
            clickPanel.setBackground(new Color(70, 180, 90)); //green
            messageLabel.setForeground(Color.WHITE);
            messageLabel.setText("CLICK NOW!");
            greenStartTime = System.currentTimeMillis();
        });
        waitTimer.setRepeats(false);
        waitTimer.start();
    }

    private long getAverage() {
        if(times.isEmpty())
            return 0;
        long sum = 0;
        for(long t : times) {
            sum += t;
        }
        return sum / times.size();
    }

    public void updateStatsLabel() {
        String bestStr = (bestTime == Long.MAX_VALUE) ? "--" : String.valueOf(bestTime);
        String avgStr = times.isEmpty() ? "--" : String.valueOf(getAverage());
        statsLabel.setText("Round: " + times.size() + " / " + TOTAL_ROUNDS
            + " | Best: " + bestStr + " ms | Avg: " + avgStr + " ms");
    }

    public static void main(String [] args) {
        SwingUtilities.invokeLater(() -> {
            new ReactionTimeTester().setVisible(true);
        });
    }
}