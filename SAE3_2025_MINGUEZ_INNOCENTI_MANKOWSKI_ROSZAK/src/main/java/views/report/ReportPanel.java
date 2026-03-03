package views.report;

import javax.swing.JPanel;

import models.Contact;
import models.Location;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.CompoundBorder;
import javax.swing.border.LineBorder;

import controllers.ReportController;

import views.ParkingManager;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

/**
 * Panel pour effectuer un signalement.
 */
@SuppressWarnings("serial")
public class ReportPanel extends JPanel {

    private final Contact contact;
    private final ParkingManager parent;

    private JComboBox<String> comboType;
    private JComboBox<Location> comboLocation;
    private JTextArea txtDescription;

    private JButton btnSubmit;
    private JButton btnCancel;

    private List<Location> locations;

    // Couleurs
    private static final Color PRIMARY_COLOR = new Color(99, 102, 241); // Violet/Indigo
    private static final Color TEXT_DARK = new Color(55, 65, 81);
    private static final Color TEXT_MUTED = new Color(107, 114, 128);
    private static final Color BORDER_COLOR = new Color(209, 213, 219);
    private static final Color BACKGROUND_LIGHT = new Color(249, 250, 251);

    public ReportPanel(ParkingManager parent, Contact contact, List<Location> locations) {
        this.parent = parent;
        this.contact = contact;
        this.locations = locations;

        setLayout(new GridBagLayout());
        setBackground(BACKGROUND_LIGHT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.CENTER;
        add(buildCardPanel(), gbc);

        ReportController controller = new ReportController(this, this.contact);

        btnSubmit.addActionListener(controller);
        btnCancel.addActionListener(controller);
    }

    private JPanel buildCardPanel() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(30, 40, 30, 40)));
        card.setPreferredSize(new Dimension(600, 520));
        card.setMaximumSize(new Dimension(600, 520));

        // Titre avec icone
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titlePanel.setBackground(Color.WHITE);
        titlePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel iconLabel = new JLabel("(!)");
        iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        iconLabel.setForeground(PRIMARY_COLOR);
        titlePanel.add(iconLabel);

        JLabel titleLabel = new JLabel("Signaler un problème");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_DARK);
        titlePanel.add(titleLabel);

        card.add(titlePanel);
        card.add(Box.createRigidArea(new Dimension(0, 8)));

        // Sous-titre
        JLabel subtitleLabel = new JLabel(
                "<html>Décrivez le problème rencontré. Notre équipe examinera votre signalement dans les plus brefs délais.</html>");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(TEXT_MUTED);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(subtitleLabel);
        card.add(Box.createRigidArea(new Dimension(0, 25)));

        // Type de problème
        card.add(createFieldLabel("Type de problème *"));
        card.add(Box.createRigidArea(new Dimension(0, 6)));

        String[] reportTypes = {
                "Sélectionnez un type de problème",
                "Place occupée illégalement",
                "Problème de paiement",
                "Dégradation / Vandalisme",
                "Problème d'accès au parking",
                "Problème de signalisation",
                "Autre"
        };

        comboType = new JComboBox<>(reportTypes);
        comboType.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        comboType.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        comboType.setAlignmentX(Component.LEFT_ALIGNMENT);
        comboType.setBackground(BACKGROUND_LIGHT);
        card.add(comboType);
        card.add(Box.createRigidArea(new Dimension(0, 18)));

        // Localisation (ComboBox avec les lieux et auto-complétion)
        card.add(createFieldLabel("Localisation (optionnel)"));
        card.add(Box.createRigidArea(new Dimension(0, 6)));

        comboLocation = new JComboBox<>();
        comboLocation.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        comboLocation.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        comboLocation.setAlignmentX(Component.LEFT_ALIGNMENT);
        comboLocation.setBackground(BACKGROUND_LIGHT);
        comboLocation.setBorder(new LineBorder(BORDER_COLOR, 1, true));

        // Ajouter l'option par défaut
        comboLocation.addItem(null); // Option vide

        // Ajouter tous les lieux
        if (locations != null) {
            for (Location loc : locations) {
                comboLocation.addItem(loc);
            }
        }

        // Renderer personnalisé pour afficher le label du lieu dans la liste déroulante
        comboLocation.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value == null) {
                    setText("-- Aucune localisation --");
                } else if (value instanceof Location) {
                    Location loc = (Location) value;
                    setText(loc.getLabel() + " - " + loc.getCity());
                }
                return this;
            }
        });

        // Éditeur personnalisé pour afficher correctement le lieu sélectionné
        comboLocation.setEditor(new javax.swing.plaf.basic.BasicComboBoxEditor() {
            @Override
            public void setItem(Object item) {
                if (item == null) {
                    editor.setText("");
                } else if (item instanceof Location) {
                    Location loc = (Location) item;
                    editor.setText(loc.getLabel() + " - " + loc.getCity());
                } else {
                    editor.setText(item.toString());
                }
            }
        });

        // Auto-complétion: taper des lettres pour rechercher
        setupAutoComplete(comboLocation);

        card.add(comboLocation);

        JLabel locHint = new JLabel("Sélectionnez le lieu concerné par le problème.");
        locHint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        locHint.setForeground(TEXT_MUTED);
        locHint.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(locHint);
        card.add(Box.createRigidArea(new Dimension(0, 18)));

        // Description
        card.add(createFieldLabel("Description du problème *"));
        card.add(Box.createRigidArea(new Dimension(0, 6)));

        txtDescription = new JTextArea(4, 30);
        txtDescription.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        txtDescription.setBorder(new EmptyBorder(10, 12, 10, 12));
        txtDescription.setBackground(BACKGROUND_LIGHT);

        JScrollPane scrollPane = new JScrollPane(txtDescription);
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollPane.setBorder(new LineBorder(BORDER_COLOR, 1, true));
        scrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        card.add(scrollPane);

        JLabel descHint = new JLabel("Plus vous serez précis, plus nous pourrons résoudre le problème rapidement.");
        descHint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        descHint.setForeground(TEXT_MUTED);
        descHint.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(descHint);
        card.add(Box.createRigidArea(new Dimension(0, 25)));

        // Boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        btnCancel = new JButton("Annuler");
        btnCancel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnCancel.setForeground(TEXT_DARK);
        btnCancel.setBackground(Color.WHITE);
        btnCancel.setFocusPainted(false);
        btnCancel.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(10, 35, 10, 35)));
        btnCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnSubmit = new JButton("Envoyer le signalement");
        btnSubmit.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setBackground(PRIMARY_COLOR);
        btnSubmit.setFocusPainted(false);
        btnSubmit.setBorderPainted(false);
        btnSubmit.setBorder(new EmptyBorder(12, 40, 12, 40));
        btnSubmit.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSubmit.setOpaque(true);

        buttonPanel.add(btnCancel);
        buttonPanel.add(btnSubmit);

        card.add(buttonPanel);

        return card;
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(TEXT_DARK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    // Méthodes pour le contrôleur

    public JComboBox<String> getComboType() {
        return comboType;
    }

    public JComboBox<Location> getComboLocation() {
        return comboLocation;
    }

    public Location getSelectedLocation() {
        Object selected = comboLocation.getSelectedItem();

        // Cas 1: C'est directement un objet Location
        if (selected instanceof Location) {
            return (Location) selected;
        }

        // Cas 2: C'est une String (après filtrage) - chercher la Location
        // correspondante
        if (selected instanceof String) {
            String selectedText = ((String) selected).toLowerCase().trim();
            if (selectedText.isEmpty() || selectedText.equals("-- aucune localisation --")) {
                return null;
            }

            // Chercher dans la liste des locations
            if (locations != null) {
                for (Location loc : locations) {
                    String locText = (loc.getLabel() + " - " + loc.getCity()).toLowerCase();
                    if (locText.equals(selectedText) || loc.getLabel().toLowerCase().equals(selectedText)) {
                        return loc;
                    }
                }
            }
        }

        // Cas 3: Chercher par index sélectionné
        int selectedIndex = comboLocation.getSelectedIndex();
        if (selectedIndex > 0 && selectedIndex < comboLocation.getItemCount()) {
            Object item = comboLocation.getItemAt(selectedIndex);
            if (item instanceof Location) {
                return (Location) item;
            }
        }

        return null;
    }

    public JTextArea getTxtDescription() {
        return txtDescription;
    }

    public Contact getContact() {
        return contact;
    }

    public ParkingManager getParentFrame() {
        return parent;
    }

    public void showMessage(String message, String title, int type) {
        JOptionPane.showMessageDialog(this, message, title, type);
    }

    public void clearForm() {
        comboType.setSelectedIndex(0);
        comboLocation.setSelectedIndex(0);
        txtDescription.setText("");
    }

    /**
     * Configure le filtrage dynamique pour un JComboBox de Location.
     * Filtre la liste déroulante en fonction du texte saisi.
     */
    private void setupAutoComplete(JComboBox<Location> combo) {
        combo.setEditable(true);

        JTextField editor = (JTextField) combo.getEditor().getEditorComponent();
        editor.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        final boolean[] isFiltering = { false };

        editor.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (isFiltering[0])
                    return;

                int keyCode = e.getKeyCode();
                // Ignorer les touches de navigation
                if (keyCode == KeyEvent.VK_UP || keyCode == KeyEvent.VK_DOWN ||
                        keyCode == KeyEvent.VK_ENTER || keyCode == KeyEvent.VK_ESCAPE) {
                    return;
                }

                String text = editor.getText().trim().toLowerCase();

                isFiltering[0] = true;

                // Sauvegarder la position du curseur
                int caretPos = editor.getCaretPosition();

                // Vider et reconstruire la liste filtrée
                combo.removeAllItems();

                // Toujours ajouter l'option vide
                combo.addItem(null);

                // Ajouter les lieux qui correspondent
                if (locations != null) {
                    for (Location loc : locations) {
                        if (text.isEmpty()) {
                            // Si pas de texte, afficher tout
                            combo.addItem(loc);
                        } else {
                            // Filtrer par label ou ville
                            String label = loc.getLabel().toLowerCase();
                            String city = loc.getCity().toLowerCase();
                            if (label.contains(text) || city.contains(text)) {
                                combo.addItem(loc);
                            }
                        }
                    }
                }

                // Restaurer le texte et la position du curseur
                editor.setText(text);
                editor.setCaretPosition(Math.min(caretPos, text.length()));

                // Ouvrir la popup pour montrer les résultats filtrés
                if (!text.isEmpty() && combo.getItemCount() > 1) {
                    combo.showPopup();
                }

                isFiltering[0] = false;
            }
        });

        // Quand on sélectionne un item manuellement, mettre à jour l'éditeur
        combo.addActionListener(e -> {
            if (isFiltering[0])
                return;
            Object selected = combo.getSelectedItem();
            if (selected instanceof Location) {
                Location loc = (Location) selected;
                isFiltering[0] = true;
                editor.setText(loc.getLabel() + " - " + loc.getCity());
                isFiltering[0] = false;
            }
        });
    }
}
