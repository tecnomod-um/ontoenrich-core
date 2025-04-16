package org.ontoenrich.core.metrics.locality;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

public class LrLocalityDistanceMatrix extends HashMap<String, HashMap<String, Double>> {
	
	private static final long serialVersionUID = 1L;
	
	public String idMatrix = null;

    public LrLocalityDistanceMatrix(String idMatrix) {
        super();
        this.idMatrix = idMatrix;
    }

    public void set(String xComponent, String yComponente, Double value) {

        // Recuperamos el vector de las x...
        HashMap<String, Double> xComponetVector = this.get(xComponent);
        if (xComponetVector == null) {
            xComponetVector = new HashMap<String, Double>();
            this.put(xComponent, xComponetVector);
        }

        // Lo regisramos en el vector de las y (redondeando su valor)...
        value = Math.round(value * 100.0) / 100.0;
        xComponetVector.put(yComponente, value);

    }

    public Double get(String xComponent, String yComponente) {

        // Recuperamos el vector de las x...
        HashMap<String, Double> xComponetVector = this.get(xComponent);
        if (xComponetVector == null) {
            return -1.0;
        }

        // Lo regisramos en el vector de las y...
        Double result = xComponetVector.get(yComponente);

        if (result == null) {
            return -1.0;
        }

        return result;

    }
    
    public ArrayList<Double> toDoubleArray() {

        ArrayList<Double> result = new ArrayList<Double>();
        
        Iterator<String> itEjeX = this.keySet().iterator();
        while (itEjeX.hasNext()) {
            String currentX = itEjeX.next();
            HashMap<String, Double> ejeY = this.get(currentX);
            Iterator<String> itEjeY = ejeY.keySet().iterator();
            while (itEjeY.hasNext()) {
                String currentY = itEjeY.next();
                Double currentValue = ejeY.get(currentY);
                result.add(currentValue);
                
            }

        }

        return result;
    }

    public String toString() {

        String result = "";

        Iterator<String> itEjeX = this.keySet().iterator();
        while (itEjeX.hasNext()) {
            String currentX = itEjeX.next();
            HashMap<String, Double> ejeY = this.get(currentX);
            Iterator<String> itEjeY = ejeY.keySet().iterator();
            while (itEjeY.hasNext()) {
                String currentY = itEjeY.next();
                Double currentValue = ejeY.get(currentY);
                result = result + currentValue.toString() + " ";
            }
            result = result + "\n";
        }
        return result;

    }
}
