package org.ontoenrich.core;

import java.util.ArrayList;
import java.util.List;

public class Label implements Comparable<Label> {
    
    private String idLabel; 
    private String strLabel;
    private List<NlpAnnotation> nlpAnnotations = null;

    public Label ( String id, String sentence ) {
        this.idLabel = id;
        this.strLabel = sentence.trim();
    }    
    
    // GETTER AND SETTERS
    
    public String getIdLabel() {
		return this.idLabel;
	}
    
	public void setIdLabel(String idLabel) {
		this.idLabel = idLabel;
	}
    
    public String getStrLabel() {
		return strLabel;
	}
    
	public void setStrLabel(String strLabel) {
		this.strLabel = strLabel;
	}
    
    public List<NlpAnnotation> getNlpAnnotations() {
    	if ( nlpAnnotations == null ) {
    		nlpAnnotations = new ArrayList<NlpAnnotation>();
    	}
		return nlpAnnotations;
	}
    
    public void setNlpAnnotations(List<NlpAnnotation> nlpAnnotations) {
		this.nlpAnnotations = nlpAnnotations;
	}
    
    // OTHER METHODS   
    
    public int compareTo(Label externalLabel) {
                
        if ( this.idLabel.compareTo(externalLabel.idLabel) == 0 ) return 0;

        return -1;
        
    }
           
}
