package salabook;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Color;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatClientProperties;

/**
 * Entry point dell'applicazione SalaBook.
 * Applica tema FlatLaf con personalizzazioni avanzate per un look moderno.
 */
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
            
            // Personalizzazioni avanzate - Look moderno e professionale
            setupAdvancedTheme();
            
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setLocation(100, 100);
            frame.setSize(1100, 750);
            frame.setVisible(true);
        });
    }
    
    private static void setupAdvancedTheme() {
        // Colori base moderni
        Color accentColor = new Color(0, 150, 220);     // Blu brillante
        Color accentLight = new Color(70, 180, 255);
        Color bgDark = new Color(30, 30, 35);
        Color bgPanel = new Color(40, 40, 45);
        Color borderColor = new Color(60, 60, 70);
        Color textColor = new Color(230, 230, 235);
        
        // Pulsanti - stile moderno
        UIManager.put("Button.arc", 6);
        UIManager.put("Button.foreground", textColor);
        UIManager.put("Button.background", new Color(50, 50, 55));
        UIManager.put("Button.hoverBackground", accentColor);
        UIManager.put("Button.pressedBackground", new Color(0, 130, 200));
        UIManager.put("Button.focusedBackground", accentColor);
        UIManager.put("Button.borderWidth", 1);
        UIManager.put("Button.border", "10,10,10,10");
        UIManager.put("Button.focusWidth", 2);
        UIManager.put("Button.focusBorderColor", accentLight);
        
        // Campi di testo
        UIManager.put("TextField.arc", 6);
        UIManager.put("TextField.background", new Color(50, 50, 55));
        UIManager.put("TextField.foreground", textColor);
        UIManager.put("TextField.borderWidth", 1);
        UIManager.put("TextField.focusedBackground", new Color(55, 55, 60));
        UIManager.put("TextField.focusedBorderColor", accentColor);
        
        // Tabella
        UIManager.put("Table.background", bgPanel);
        UIManager.put("Table.foreground", textColor);
        UIManager.put("Table.gridColor", new Color(60, 60, 70));
        UIManager.put("Table.selectionBackground", accentColor);
        UIManager.put("Table.selectionForeground", Color.WHITE);
        UIManager.put("Table.alternateRowBackground", new Color(43, 43, 48));
        UIManager.put("TableHeader.background", new Color(45, 45, 50));
        UIManager.put("TableHeader.foreground", accentLight);
        
        // ComboBox
        UIManager.put("ComboBox.arc", 6);
        UIManager.put("ComboBox.background", new Color(50, 50, 55));
        UIManager.put("ComboBox.foreground", textColor);
        UIManager.put("ComboBox.focusedBackground", new Color(55, 55, 60));
        
        // ScrollBar
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("ScrollBar.thumbArc", 6);
        UIManager.put("ScrollBar.thumbInsets", "2,2,2,2");
        
        // Componenti
        UIManager.put("Component.arc", 6);
        UIManager.put("Component.focusWidth", 2);
        UIManager.put("Component.focusBorderColor", accentColor);
        
        // Dialogo
        UIManager.put("Dialog.background", bgDark);
        UIManager.put("Panel.background", bgDark);
        UIManager.put("Label.foreground", textColor);
        
        // Effetti
        UIManager.put("Component.focusColor", new Color(100, 200, 255, 50));
    }
}
