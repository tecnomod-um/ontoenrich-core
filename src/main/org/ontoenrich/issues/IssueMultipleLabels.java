package org.ontoenrich.issues;

import org.semanticweb.owlapi.model.OWLClass;

public class IssueMultipleLabels implements Issue {

	private OWLClass owlClass;
	private Integer numOfLabels;
	private String message;
	
	public IssueMultipleLabels(OWLClass owlClass, Integer numOfLabels, String message) {
		this.owlClass = owlClass;
		this.numOfLabels = numOfLabels;
		this.message = message;
	}
	
	public OWLClass getOwlClass() {
		return owlClass;
	}
	
	public Integer getNumOfLabels() {
		return numOfLabels;
	}
	
	@Override
	public String getMessage() {
		return this.message;
	}

}
