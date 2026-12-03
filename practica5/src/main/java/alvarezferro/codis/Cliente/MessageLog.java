package alvarezferro.codis.Cliente;

import java.util.ArrayDeque;

public class MessageLog extends ArrayDeque<String>{
    private int size;

    public MessageLog(int size) {
        super();
        this.size=0;
    }

    // Actua como DoubleQueue (esto es, una cola FIFO y LIFO) circular (los elementos mas antiguos se eliminan si esta saturada)
    @Override 
    public boolean add(String mensaje) {
        if(size() == size)
            pollFirst();
        else
            size++;

        return super.add(mensaje);
    }

    public String getFullLog() {
        return String.join("\n", this);
    }
}
