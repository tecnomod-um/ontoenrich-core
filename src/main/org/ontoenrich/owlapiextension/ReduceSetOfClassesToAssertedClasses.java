package org.ontoenrich.owlapiextension;

import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.stream.Stream;

import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLClassExpression;

import uk.ac.manchester.cs.owl.owlapi.OWLClassImpl;

public class ReduceSetOfClassesToAssertedClasses {

	/**
     * Given a set of classes both asserted and inferred, this method returns those classes that are asserted.
     * 
     * @param setClassExpresions
     * 
     * @return Input set reduced to the asserted classes
     */
    public static Collection<OWLClass> execute ( Stream<OWLClassExpression> setClassExpresions ) {
        
    	// OLD NAME... getReduceToAssertedAxioms
    	
        HashSet<OWLClass> result = new HashSet<OWLClass>();
        Iterator<OWLClassExpression> it = setClassExpresions.iterator();
        while (it.hasNext() ) {
        	OWLClassExpression currentClassExpression = it.next();
            if ( ( OWLClassImpl.class.isInstance(currentClassExpression ) ) ) {
                result.add((OWLClass) currentClassExpression);
            }
        }
        
        return result;
        
    }
	
}
