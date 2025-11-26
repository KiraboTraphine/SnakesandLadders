package bd.snakeandladers;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.*; // Used for Map, Random, and ArrayList
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.net.URL;
import javax.swing.ImageIcon;

/**
 * REWRITTEN CODE: Uses Linked Lists for Player State and Insertion Sort for Rankings.
 * FIX: Resolved compilation syntax error on line 126 (numberOfPlayers typo).
 */
public class gameInterface extends JFrame {

    // --- GAME CONSTANTS ---
    private static final int BOARD_SIZE = 100;
    private static final int GRID_DIM = 10;
    private final Color[] PLAYER_COLORS = {Color.RED, Color.BLUE, new Color(34, 139, 34), Color.ORANGE};
    
    // --- INPUT CONSTANTS ---
    final int MAX_PLAYER = 4;
    final int QUESTION_MESSAGE = 3;
    final static int ERROR_MESSAGE = 0;

    // --- DATA STRUCTURE: Circular Linked List Node ---
  
    class PlayerNode {
        String name;
        int position; 
        JLabel tokenLabel; 
        JLabel statusLabel; 
        PlayerNode next; 
    
        public PlayerNode(String name, int index) {
            this.name = name;
            this.position = 1;
            this.tokenLabel = createTokenLabel(index);
            this.statusLabel = createStatusLabel(name, index);
        }
    }

    // ---Linked List Implementation ---
    private PlayerNode head; 
    private PlayerNode currentPlayer; 
    
    private int numberOfPlayers;
    private final Random random = new Random();

    // --- GAME MAP (Snakes and Ladders) ---
    private final Map<Integer, Integer> jumpMap = new HashMap<>();

    // --- UI COMPONENTS ---
    private Image backgroundImage;  
    private JPanel boardPanel;
    private JPanel infoPanel;
    private JButton rollButton;
    private JLabel diceLabel;
    private JLabel messageLabel;
    private JLabel[] squareLabels;  
    private JPanel playerListPanel; 

    public gameInterface() {
        startGameSetup();
    }

    // ----------------------------------------------------------------------
    // --- SETUP METHODS ---
    // ----------------------------------------------------------------------

    private void startGameSetup() {
        if (boardPanel != null) {
             getContentPane().removeAll();
             revalidate();
             repaint();
        }
        // HEAD AND CURRENTPLAYER INITIALIZATION********************************************************************
        head = null;
        currentPlayer = null;
        //HEAD AND CURRENTPLAYER JDJDJ*****************************************************************
        try {
            URL imageURL = new File("src/snakew.jpeg").toURI().toURL();
            if (imageURL != null) {
                backgroundImage = ImageIO.read(imageURL);
            }
        } catch (IOException e) {
            System.err.println("Error loading board image: " + e.getMessage());
            backgroundImage = null;
        }

        String question = JOptionPane.showInputDialog(this, "Enter the number of players (2-4) :", "Start Game", QUESTION_MESSAGE);
        try {
            numberOfPlayers = Integer.parseInt(question);
            if (numberOfPlayers <= 1 || numberOfPlayers > MAX_PLAYER) {
                JOptionPane.showMessageDialog(this, "Invalid number of players. Must be between 2 and 4.", "Error", ERROR_MESSAGE);
                System.exit(0);
            }
        } catch (NumberFormatException | NullPointerException e) {
            
            System.exit(0);
            return;
        }
        
        String[] tempNames = new String[numberOfPlayers];
        if (!getNamesFromUser(tempNames)) {
             System.exit(0); 
             return;
        }
        
        setupJumpMap();

        setTitle("Snakes and Ladders Game Group work");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(15, 15));
        setSize(900, 700); 
        
        initializeGame(numberOfPlayers, tempNames);

        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    private boolean getNamesFromUser(String[] tempNames) {
        JPanel panel = new JPanel(new GridLayout(numberOfPlayers, 2, 5, 5));
        // FIX: Syntax error corrected here (was 'numberOfPlayerS')
        JTextField[] nameFields = new JTextField[numberOfPlayers]; 

        for (int i = 0; i < numberOfPlayers; i++) {
            nameFields[i] = new JTextField(15);
            panel.add(new JLabel("Player " + (i + 1) + " (Token " + (i+1) + "):")); 
            panel.add(nameFields[i]);
        }
        
        int option = JOptionPane.showConfirmDialog(this, panel, 
             "Enter Player Names", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (option == JOptionPane.OK_OPTION) {
            for (int i = 0; i < numberOfPlayers; i++) {
                String name = nameFields[i].getText().trim();
                tempNames[i] = name.isEmpty() ? "Player " + (i + 1) : name;
            }
            return true;
        }
        return false;
    }
    
    private void setupJumpMap() {
         jumpMap.put(1, 38); jumpMap.put(4, 14); jumpMap.put(9, 31); jumpMap.put(21, 42);
         jumpMap.put(28, 84); jumpMap.put(51, 67); jumpMap.put(80, 100); jumpMap.put(71, 91);
         jumpMap.put(98, 79); jumpMap.put(95, 75); jumpMap.put(87, 24); jumpMap.put(17, 7);
         jumpMap.put(64, 60); jumpMap.put(62, 19); jumpMap.put(54, 34); jumpMap.put(93, 73);
    }
    
    // --- UI Component Creation ---

    private JLabel createTokenLabel(int index) {
        final int tokenSize = 35;
        JLabel token = new JLabel(String.valueOf(index + 1)) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(new Color(PLAYER_COLORS[index].getRed(), PLAYER_COLORS[index].getGreen(), PLAYER_COLORS[index].getBlue(), 240));
                g.fillOval(0, 0, getWidth(), getHeight());
                g.setColor(Color.WHITE);
                g.drawOval(0, 0, getWidth() - 1, getHeight() - 1);
                super.paintComponent(g); 
            }
        };
        token.setHorizontalAlignment(SwingConstants.CENTER);
        token.setForeground(Color.WHITE);
        token.setFont(new Font("Arial", Font.BOLD, 14));
        token.setPreferredSize(new Dimension(tokenSize, tokenSize)); 
        return token;
    }

    private JLabel createStatusLabel(String name, int index) {
        JLabel status = new JLabel(String.format("%d. %s: Pos 1", index + 1, name));
        status.setFont(new Font("Arial", Font.BOLD, 16));
        status.setForeground(PLAYER_COLORS[index]);
        status.setAlignmentX(Component.LEFT_ALIGNMENT);
        status.setBorder(BorderFactory.createEmptyBorder());
        return status;
    }

    private ImageIcon getDiceImage(int roll) {
        String fileName = (roll == 0 ? "1" : String.valueOf(roll)) + ".png";
        try {
            URL imageURL = new File("src/" + fileName).toURI().toURL();
            if (imageURL != null) {
                Image img = ImageIO.read(imageURL);
                Image resizedImg = img.getScaledInstance(70, 70, Image.SCALE_SMOOTH);
                return new ImageIcon(resizedImg);
            } else { return null; }
        } catch (IOException e) {
            System.err.println("Error loading dice image: " + e.getMessage());
            return null;
        }
    }
    
    // --- Initialization ---

    private void initializeGame(int num, String[] names) {
       
        PlayerNode lastNode = null;
        for (int i = 0; i < num; i++) {
            PlayerNode newNode = new PlayerNode(names[i], i);
            
            if (head == null) {
                head = newNode;
            } else {
                lastNode.next = newNode;
            }
            lastNode = newNode;
        }
        if (head != null) {
            lastNode.next = head; 
        }
        
        currentPlayer = head;
        
        // 2. Initialize Board GUI
        boardPanel = new JPanel(new GridLayout(GRID_DIM, GRID_DIM)) {
             @Override
             protected void paintComponent(Graphics g) {
                 super.paintComponent(g);
                 if (backgroundImage != null) {
                     g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                 } else {
                     g.setColor(new Color(230, 255, 230)); 
                     g.fillRect(0, 0, getWidth(), getHeight());
                 }
             }
         };

         boardPanel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 5));
         squareLabels = new JLabel[BOARD_SIZE];
         initializeBoardGUI(); 
         add(boardPanel, BorderLayout.CENTER);

         // 3. Initialize Info/Control Panel
         infoPanel = new JPanel();
         infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
         infoPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
         
         diceLabel = new JLabel();
         diceLabel.setHorizontalAlignment(SwingConstants.LEFT);
         diceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
         diceLabel.setPreferredSize(new Dimension(80, 80));
         infoPanel.add(diceLabel);
         infoPanel.add(Box.createVerticalStrut(25));
ImageIcon playIcon = new ImageIcon("src/PLAY.png"
        );
Image originalImage = playIcon.getImage();
        
        // 2. Scale the image to a new size (e.g., 16x16 pixels)
        // Adjust these dimensions (16, 16) as needed for your desired small size.
        Image scaledImage = originalImage.getScaledInstance(
            16, // Width in pixels
            16, // Height in pixels
            Image.SCALE_SMOOTH// Use a high-quality scaling algorithm
        );
        
        // 3. Create a NEW ImageIcon from the scaled image
        ImageIcon scaledPlayIcon = new ImageIcon(scaledImage);
         rollButton = new JButton(" Play");
         rollButton.setIcon(scaledPlayIcon);
         rollButton.setForeground(Color.WHITE);
         rollButton.setCursor(new Cursor(Cursor.HAND_CURSOR));


  rollButton.setBackground(new Color(0, 200, 0));

 
rollButton.setOpaque(true);
rollButton.setBorderPainted(false);
rollButton.setFocusPainted(false);
        
         
         rollButton.setFont(new Font("Arial", Font.BOLD, 22));
         rollButton.setAlignmentX(Component.LEFT_ALIGNMENT);
         // Fixed method reference issue
         rollButton.addActionListener(e -> handleRoll(e));
         infoPanel.add(rollButton);
         
         infoPanel.add(Box.createVerticalStrut(25));
         
         playerListPanel = new JPanel();
         playerListPanel.setLayout(new BoxLayout(playerListPanel, BoxLayout.Y_AXIS));
         playerListPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(), "Player Rankings "));
         playerListPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
         infoPanel.add(playerListPanel);
         
         infoPanel.add(Box.createVerticalStrut(25));
         
         messageLabel = new JLabel();
         messageLabel.setFont(new Font("Arial", Font.ITALIC, 14));
         messageLabel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(), "Current Action"));
         messageLabel.setHorizontalAlignment(SwingConstants.CENTER);
         messageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
         infoPanel.add(messageLabel);

         infoPanel.add(Box.createVerticalGlue());

         add(infoPanel, BorderLayout.EAST);
         
         // 4. Initial UI Update
         updateBoardGUI();
         updateRankingList();
         updateMessage(String.format("%s's turn. Roll to begin!", currentPlayer.name));
         
         revalidate();
         repaint();
    }

    private void initializeBoardGUI() {
         for (int visualIndex = 0; visualIndex < BOARD_SIZE; visualIndex++) {
             JLabel square = new JLabel("", SwingConstants.CENTER); 
             square.setOpaque(false); 
             square.setBorder(null); 
             square.setLayout(new GridBagLayout()); 
             squareLabels[visualIndex] = square;
             boardPanel.add(square);
         }
    }
    
    // ----------------------------------------------------------------------
    // --- Game Logic ---
    // ----------------------------------------------------------------------

    private void handleRoll(ActionEvent e) {
        if (!rollButton.isEnabled()) return;

        rollButton.setEnabled(false);
        
        int roll = random.nextInt(6)+1;  
        
        
        ImageIcon diceIcon = getDiceImage(roll);
        
        diceLabel.setIcon(diceIcon);
        diceLabel.setText("");  
        diceLabel.setBorder(null); 
        
        updateMessage(String.format("%s rolled a %d.", currentPlayer.name, roll));
        
        // Using explicit javax.swing.Timer to resolve ambiguity
        javax.swing.Timer timer = new javax.swing.Timer(700, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                ((javax.swing.Timer)evt.getSource()).stop();
                movePlayer(roll);
            }
        });
        timer.start();
    }

    private void movePlayer(int roll) {
        int oldPosition = currentPlayer.position;
        int newPosition = oldPosition + roll;

        updateMessage(String.format("%s moving from %d...", currentPlayer.name, oldPosition));

        if (newPosition > BOARD_SIZE) {
            updateMessage(String.format("%s needs %d or less to win. Stays on %d.", 
                                         currentPlayer.name, (BOARD_SIZE - oldPosition), oldPosition));
            endTurn();
            return;
        }

        currentPlayer.position = newPosition;
        updateBoardGUI();
        updateRankingList();
        
        if (jumpMap.containsKey(newPosition)) {
            int finalPosition = jumpMap.get(newPosition);
            
            // Using explicit javax.swing.Timer to resolve ambiguity
            javax.swing.Timer jumpTimer = new javax.swing.Timer(700, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent evt) {
                    ((javax.swing.Timer)evt.getSource()).stop();
                    
                    if (finalPosition > newPosition) {
                        updateMessage(String.format("%s found a LADDER! Climbing from %d to %d.", 
                                                     currentPlayer.name, newPosition, finalPosition));
                    } else {
                        updateMessage(String.format("%s hit a SNAKE! Sliding from %d down to %d.", 
                                                     currentPlayer.name, newPosition, finalPosition));
                    }
                    
                    currentPlayer.position = finalPosition;
                    updateBoardGUI();   
                    updateRankingList();
                    
                    if (finalPosition == BOARD_SIZE) { 
                        handleWin();
                    } else {
                        endTurn();
                    }
                }
            });
            jumpTimer.start();
        } else {
            if (newPosition == BOARD_SIZE) {
                handleWin();
            } else {
                endTurn();
            }
        }
    }
    
    private void endTurn() {
        currentPlayer = currentPlayer.next; 
        rollButton.setEnabled(true);
        
        updateMessage(String.format("It is now %s's turn. Roll the dice!", currentPlayer.name));
        updateBoardGUI();
        updateRankingList();
    }
    
    private void handleWin() {
        rollButton.setEnabled(false);
        String winnerMessage = String.format("🎉 GAME OVER! %s has won the game! 🎉", currentPlayer.name);
        updateMessage(winnerMessage);
        
        int playAgain = JOptionPane.showConfirmDialog(this, 
            winnerMessage + "\n\nDo you want to play another game?", 
            "Game End", 
            JOptionPane.YES_NO_OPTION, 
            JOptionPane.INFORMATION_MESSAGE);
        
        if (playAgain == JOptionPane.YES_OPTION) {
            startGameSetup();
        } else {
            System.exit(0);
        }
    }

    // ----------------------------------------------------------------------
    // --- DSA Methods ---
    // ----------------------------------------------------------------------

    /**
     * ALGORITHM: Insertion Sort applied to Player Rankings (O(n^2)).
     */
    private void updateRankingList() {
        // 1. Traverse the Circular Linked List and extract player nodes for sorting.
        ArrayList<PlayerNode> players = new ArrayList<>();
        PlayerNode current = head;
        if (current != null) {
            do {
                players.add(current);
                current = current.next;
            } while (current != head);
        }
        
        // 2. Perform Insertion Sort
        for (int i = 1; i < players.size(); i++) {
            PlayerNode key = players.get(i);
            int j = i - 1;
            
            while (j >= 0 && players.get(j).position < key.position) {
                players.set(j + 1, players.get(j));
                j = j - 1;
            }
            players.set(j + 1, key);
        }

        // 3. Update the GUI Ranking Panel
        playerListPanel.removeAll();
        
        for (int i = 0; i < players.size(); i++) {
            PlayerNode player = players.get(i);
            String statusText = String.format("%d. %s: Pos %d", i + 1, player.name, player.position);
            player.statusLabel.setText(statusText);
            
            if (player == currentPlayer && rollButton.isEnabled()) {
                 player.statusLabel.setFont(new Font("Arial", Font.BOLD, 18));
            } else {
                 player.statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
            }
            
            playerListPanel.add(player.statusLabel);
        }
        playerListPanel.revalidate();
        playerListPanel.repaint();
    }
    
    private void updateBoardGUI() {
        // 1. Clear all tokens
        for (JLabel square : squareLabels) {
            square.removeAll();
            square.revalidate();
            square.repaint();
        }

        // 2. Traverse the Linked List to place tokens
        PlayerNode current = head;
        if (current != null) {
            do {
                int position = current.position;
                int visualIndex = getVisualIndex(position);
                
                JLabel square = squareLabels[visualIndex];
                square.add(current.tokenLabel, new GridBagConstraints());
                square.revalidate();
                square.repaint();
                
                current = current.next;
            } while (current != head);
        }
    }

    // ----------------------------------------------------------------------
    // --- Helper Methods ---
    // ----------------------------------------------------------------------
    
    private int getVisualIndex(int square) {
         int index = square - 1; 
         int row = index / GRID_DIM; 
         int col = index % GRID_DIM; 
         int visualRow = GRID_DIM - 1 - row; 
         if (row % 2 != 0) { col = GRID_DIM - 1 - col; }
         return visualRow * GRID_DIM + col;
    }
    
    private void updateMessage(String message) {
        messageLabel.setText("<html><center>" + message + "</center></html>");  
    }

    // --- Main Method ---

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
             System.err.println("Could not set system look and feel: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> new gameInterface());

    }
}

