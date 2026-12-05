package alvarezferro.codis.Cliente.UI;

import javax.swing.AbstractListModel;
import java.util.ArrayList;
import java.util.List;

public class ModeloListaSolicitudes extends AbstractListModel<String> {
    java.util.List<String> elementos;

    public ModeloListaSolicitudes(){
        this.elementos=new ArrayList<String>();
    }

    public int getSize(){
        return this.elementos.size();
    }

    public String getElementAt(int i){
        return elementos.get(i);
    }

    public void nuevoElemento(String e){
        this.elementos.add(e);
        fireIntervalAdded(this, this.elementos.size()-1, this.elementos.size()-1);
    }

    public void borrarElemento(int i){
        this.elementos.remove(i);
        fireIntervalRemoved(this,i,i);
    }

    public void borrarElemento(String elemento){
        int i = this.elementos.lastIndexOf(elemento); // No deberia haber duplicados.
        if(i == -1)
            return;
        else 
            borrarElemento(i);
    }

    public void setElementos(List<String> elementos){
        this.elementos=elementos;
        fireContentsChanged(this, 0, elementos.size()-1);
    }

    public java.util.List<String> getElementos(){
        return this.elementos;
    }

}
