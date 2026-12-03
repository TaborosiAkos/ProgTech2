package Beadando2;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Game extends JFrame {
    private static final int[] BOARD_SIZES = {5, 7, 9};

    private final JComboBox<Integer> sizeSelector = new JComboBox<>();
    private final JLabel turnLabel = new JLabel();
    private final JLabel messageLabel = new JLabel("Válassz egy hajót, majd egy irányt.");
    private final BoardPanel boardPanel = new BoardPanel();
    private Cell[][] board;
    private Player[] players;
    private SpaceShip selectedShip;
    private int boardSize;
    private int currentPlayer;

    public Game(int size) {
        setTitle("Űrhajós amőba");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        topPanel.add(new JLabel("Táblaméret:"));
        for (int boardSize : BOARD_SIZES) {
            sizeSelector.addItem(boardSize);
        }
        topPanel.add(sizeSelector);

        JButton newGameButton = new JButton("Új játék");
        newGameButton.addActionListener(event -> startNewGame((Integer) sizeSelector.getSelectedItem()));
        topPanel.add(newGameButton);
        topPanel.add(turnLabel);
        add(topPanel, BorderLayout.NORTH);

        boardPanel.setPreferredSize(new Dimension(560, 560));
        add(boardPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(messageLabel, BorderLayout.NORTH);
        JPanel directionButtons = new JPanel();
        addDirectionButton(directionButtons, "Fel", 0, -1);
        addDirectionButton(directionButtons, "Le", 0, 1);
        addDirectionButton(directionButtons, "Balra", -1, 0);
        addDirectionButton(directionButtons, "Jobbra", 1, 0);
        bottomPanel.add(directionButtons, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        sizeSelector.setSelectedItem(size);
        startNewGame(size);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void addDirectionButton(JPanel panel, String label, int dx, int dy) {
        JButton button = new JButton(label);
        button.addActionListener(event -> moveSelectedShip(dx, dy));
        panel.add(button);
    }

    private void startNewGame(int size) {
        boardSize = size;
        int center = size / 2;
        board = new Cell[size][size];
        players = new Player[]{
            new Player("Játékos 1", size - 1, "blue"),
            new Player("Játékos 2", size - 1, "red")
        };
        selectedShip = null;
        currentPlayer = 0;

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                board[row][col] = new Cell(col, row);
            }
        }
        board[center][center].setBlackhole(true);

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (row == center && col == center) {
                    continue;
                }
                if (row == col || row + col == size - 1) {
                    Player owner = col < center ? players[0] : players[1];
                    board[row][col].setSpaceShip(new SpaceShip(col, row, owner));
                }
            }
        }

        messageLabel.setText("Válassz egy hajót, majd egy irányt.");
        updateTurnLabel();
        boardPanel.repaint();
    }

    private void selectShipAt(int col, int row) {
        SpaceShip ship = board[row][col].getSpaceShip();
        if (ship == null) {
            selectedShip = null;
            messageLabel.setText("Ezen a mezőn nincs űrhajó.");
        } else if (ship.getOwner() != players[currentPlayer]) {
            selectedShip = null;
            messageLabel.setText("Most a másik játékos következik.");
        } else {
            selectedShip = ship;
            messageLabel.setText("Kiválasztottad az űrhajót. Válassz irányt.");
        }
        boardPanel.repaint();
    }

    private void moveSelectedShip(int dx, int dy) {
        if (selectedShip == null) {
            messageLabel.setText("Először válassz ki egy saját űrhajót.");
            return;
        }

        int col = selectedShip.getX();
        int row = selectedShip.getY();
        int destinationCol = col;
        int destinationRow = row;
        int nextCol = col + dx;
        int nextRow = row + dy;
        boolean captured = false;

        while (nextCol >= 0 && nextCol < boardSize && nextRow >= 0 && nextRow < boardSize) {
            Cell nextCell = board[nextRow][nextCol];
            if (nextCell.hasBlackhole()) {
                captured = true;
                break;
            }
            if (nextCell.getSpaceShip() != null) {
                break;
            }

            destinationCol = nextCol;
            destinationRow = nextRow;
            nextCol += dx;
            nextRow += dy;
        }

        if (!captured && destinationCol == col && destinationRow == row) {
            messageLabel.setText("Ebben az irányban nem tud mozdulni az űrhajó.");
            return;
        }

        Player owner = selectedShip.getOwner();
        board[row][col].setSpaceShip(null);
        selectedShip = null;

        if (captured) {
            owner.captureShip();
        } else {
            board[destinationRow][destinationCol].setSpaceShip(
                new SpaceShip(destinationCol, destinationRow, owner)
            );
        }

        if (owner.getCapturedShips() >= owner.getSpaceshipCount() / 2) {
            JOptionPane.showMessageDialog(this, owner.getName() + " nyert!");
            startNewGame(boardSize);
            return;
        }

        currentPlayer = 1 - currentPlayer;
        messageLabel.setText(captured
            ? "Az űrhajó a fekete lyukba került."
            : "Lépés megtörtént.");
        updateTurnLabel();
        boardPanel.repaint();
    }

    private void updateTurnLabel() {
        turnLabel.setText(players[currentPlayer].getName()
            + " következik | Fekete lyuk: "
            + players[0].getCapturedShips() + " - "
            + players[1].getCapturedShips());
    }

    private Color getPlayerColor(Player player) {
        return "blue".equals(player.getColor()) ? new Color(45, 105, 220) : new Color(220, 65, 65);
    }

    private class BoardPanel extends JPanel {
        private BoardPanel() {
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent event) {
                    int cellSize = Math.min(getWidth(), getHeight()) / boardSize;
                    int offsetX = (getWidth() - cellSize * boardSize) / 2;
                    int offsetY = (getHeight() - cellSize * boardSize) / 2;
                    int col = (event.getX() - offsetX) / cellSize;
                    int row = (event.getY() - offsetY) / cellSize;

                    if (event.getX() >= offsetX && event.getY() >= offsetY
                        && col >= 0 && col < boardSize && row >= 0 && row < boardSize) {
                        selectShipAt(col, row);
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (board == null) {
                return;
            }

            Graphics2D g = (Graphics2D) graphics.create();
            int cellSize = Math.min(getWidth(), getHeight()) / boardSize;
            int offsetX = (getWidth() - cellSize * boardSize) / 2;
            int offsetY = (getHeight() - cellSize * boardSize) / 2;

            for (int row = 0; row < boardSize; row++) {
                for (int col = 0; col < boardSize; col++) {
                    int x = offsetX + col * cellSize;
                    int y = offsetY + row * cellSize;
                    Cell cell = board[row][col];
                    g.setColor((row + col) % 2 == 0 ? new Color(240, 240, 240) : Color.WHITE);
                    g.fillRect(x, y, cellSize, cellSize);

                    if (cell.hasBlackhole()) {
                        g.setColor(Color.BLACK);
                        g.fillOval(x + cellSize / 5, y + cellSize / 5,
                            cellSize * 3 / 5, cellSize * 3 / 5);
                    } else if (cell.getSpaceShip() != null) {
                        g.setColor(getPlayerColor(cell.getSpaceShip().getOwner()));
                        g.fillOval(x + cellSize / 6, y + cellSize / 6,
                            cellSize * 2 / 3, cellSize * 2 / 3);
                        if (cell.getSpaceShip() == selectedShip) {
                            g.setColor(Color.ORANGE);
                            g.setStroke(new BasicStroke(3));
                            g.drawOval(x + cellSize / 8, y + cellSize / 8,
                                cellSize * 3 / 4, cellSize * 3 / 4);
                        }
                    }

                    g.setColor(Color.DARK_GRAY);
                    g.drawRect(x, y, cellSize, cellSize);
                }
            }
            g.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Game(7));
    }
}
