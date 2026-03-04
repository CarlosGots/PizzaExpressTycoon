package com.mycompany.pizzaexpresstycoon;

import com.mycompany.pizzaexpresstycoon.vistas.LoginFrame;
import javax.swing.SwingUtilities;

public class PizzaExpressTycoon {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}