package org.ontoenrich.owlapiextension;

import org.semanticweb.owlapi.model.OWLClassExpression;

import uk.ac.manchester.cs.owl.owlapi.OWLClassImpl;

public class IsAnAssertedClass {

	/**
     * Return if a class is asserted
     * 
     * @param owlClassExpression Expression of the class to check if it is asserted
     * 
     * @return True if the class is asserted in the ontology
     */
    public static boolean execute (OWLClassExpression owlClassExpression) {
    	
    	return OWLClassImpl.class.isInstance(owlClassExpression);
    	
    }
	
}
