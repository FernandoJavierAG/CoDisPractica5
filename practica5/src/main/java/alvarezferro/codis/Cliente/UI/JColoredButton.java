package alvarezferro.codis.Cliente.UI;

import javax.swing.*;
import java.awt.*;

public class JColoredButton extends JButton{

    Color color = Color.CYAN;

    public JColoredButton(){
        super();
        setContentAreaFilled(false);
    }

    public JColoredButton(String text){
        super(text);
        setContentAreaFilled(false);
    }

    public  JColoredButton(String text, Color color){
        super(text);
        setContentAreaFilled(false);
        this.color = color;
    }

    @Override
    protected void paintComponent(Graphics g){
        Graphics2D g2 = (Graphics2D)g.create();
        g2.setPaint(new GradientPaint(
                new Point(0, getHeight()/3),
                getBackground(), 
                new Point(0, 0),  
                color));
        g2.fillRect(0, 0, getWidth(), getHeight()/3);
        g2.setPaint(new GradientPaint(
                new Point(0, getHeight()),
                color, 
                new Point(0, getHeight()/3), 
                getBackground()));
        g2.fillRect(0, getHeight()/3, getWidth(), getHeight());
        g2.dispose();

        super.paintComponent(g);
    }

    protected void changeColor(Color color) {
        this.color = color;
        repaint();
    }
}