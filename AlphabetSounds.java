package alphabet;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import javax.sound.sampled.*;

public class AlphabetSounds extends JFrame {
    
    // 26 letters nga array
    private final String[] alphabet = {
        "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", 
        "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T", 
        "U", "V", "W", "X", "Y", "Z"
    };
    
    //para ma track kung aling letter do naga display
    private int currentIndex = 0;
    
    
    private JLabel lblDisplay;
    private JButton btnPrev;
    private JButton btnPlay;
    private JButton btnNext;
    private LetterCanvas canvas;
    private Clip currentClip; // for tracking the audio to stop or play

    //xandie
    public AlphabetSounds() {
        setTitle("Alphabet Sounds");
        setSize(500, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // to center
        setLayout(new BorderLayout(10, 10));

        
        lblDisplay = new JLabel("Letter " + (currentIndex + 1) + " of 26", SwingConstants.CENTER);
        lblDisplay.setFont(new Font("SansSerif", Font.BOLD, 18));
        
        
        canvas = new LetterCanvas(alphabet[currentIndex]);

        
        JPanel controlPanel = new JPanel(new FlowLayout());
       
        btnPrev = new JButton("<< Previous");
        btnPlay = new JButton("▶ Play Sound");
        btnNext = new JButton("Next >>");

        // Styles
        btnPrev.setFont(new Font("Arial", Font.PLAIN, 14));
        btnPlay.setFont(new Font("Arial", Font.BOLD, 16));
        btnPlay.setBackground(Color.CYAN);
        btnPlay.setFocusPainted(false);
        btnNext.setFont(new Font("Arial", Font.PLAIN, 14));

        
        add(lblDisplay, BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.SOUTH);

        controlPanel.add(btnPrev);
        controlPanel.add(btnPlay);
        controlPanel.add(btnNext);

        // event listeners
        
        btnPrev.addActionListener(e -> showPreviousLetter());
        btnNext.addActionListener(e -> showNextLetter());
        btnPlay.addActionListener(e -> playCurrentSound());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                // when the window is closed, ma stop na ang audio
                if (currentClip != null) {
                    currentClip.close();
                }
            }
        });
    }

    
    //rian
    private void updateDisplay() {
        lblDisplay.setText("Letter: " + alphabet[currentIndex]);
        // updates the text label to show current letter
        canvas.setLetter(alphabet[currentIndex]);
        canvas.repaint();
    }

    private void showNextLetter() {
        // balik sa letter A after it letter Z
        currentIndex = (currentIndex + 1) % alphabet.length;
        updateDisplay();
    }

    private void showPreviousLetter() {
        // naga cycle if ever nga sa A, pag pinindot do previous ma balik maw sa Z
        if (currentIndex > 0) {
            currentIndex--;
        } else {
            currentIndex = alphabet.length - 1;
        }
        updateDisplay();
    }
    
    
    private void playCurrentSound() {
        String letter = alphabet[currentIndex];
        
        try {
            File soundFile = new File("sounds/" + letter + ".wav");
            
            if (soundFile.exists()) {
                // stop current sounds and play the new one
                if (currentClip != null && currentClip.isRunning()) {
                    currentClip.stop();
                    currentClip.close();
                }
                playAudioFile(soundFile);
            } else {
                throw new FileNotFoundException("File not found");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Audio file 'sounds/" + letter + ".wav' not found.\nPlease ensure .wav files exist in a folder named 'sounds'.", 
                "Missing Audio", 
                JOptionPane.WARNING_MESSAGE);
        }
    }


    private void playAudioFile(File file) throws Exception {
        AudioInputStream audioStream = AudioSystem.getAudioInputStream(file);
        currentClip = AudioSystem.getClip();
        currentClip.open(audioStream);
        currentClip.start();
        // reads and open audio file, play the sound
    }

    //Michael
    // used to draw the letter
    class LetterCanvas extends JPanel {
        private String letter;

        public LetterCanvas(String letter) {
            this.letter = letter;
            setBackground(Color.WHITE);
        }

        public void setLetter(String letter) {
            this.letter = letter;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            // used to make text look smoother
            
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // bg
            g2d.setColor(new Color(255, 192, 203)); // Light Pink
            g2d.fillRect(0, 0, getWidth(), getHeight());

            // letter
            g2d.setFont(new Font("Verdana", Font.BOLD, 200));
            g2d.setColor(new Color(0, 0, 0)); // Black
            FontMetrics fm = g2d.getFontMetrics();
            
            
            int x = (getWidth() - fm.stringWidth(letter)) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            
            g2d.drawString(letter, x, y);
        }
    }

    
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AlphabetSounds app = new AlphabetSounds();
            app.setVisible(true);
        });
    }
}