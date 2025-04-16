package org.ontoenrich.owlapiextension;

import java.util.ArrayList;

import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLOntology;

public class GetOWLClass {
	
	/**
     * Return the class object if the classIRI is a class of the ontology, or null if it is not.
     * 
     * @param owlOntology Ontology that might contain the class
     * @param classIRI IRI of the class that is queried
     * @param checkExistencyTargetOntology Check if the loaded class exists in the target ontology
     * 
     * @return The object with the class of null if it does not exist
     */
	public static OWLClass execute(OWLOntology owlOntology, String classIRI, boolean checkExistencyTargetOntology) {
    	
    	if ( classIRI.compareToIgnoreCase("owl:Thing") == 0 ) {
    		return owlOntology.getOWLOntologyManager().getOWLDataFactory().getOWLThing();
    	}
    	else {
    		OWLClass owlClass =  GetOWLClassIRIObject.execute(owlOntology, classIRI);
    		// Check if the class exists in the ontology...
    		if ( checkExistencyTargetOntology ) {
    			/* OWL API v5*/
    			ArrayList<OWLClass> classes = new ArrayList<OWLClass>();
    			owlOntology.classesInSignature().forEach(classes::add);
    			for (OWLClass currentClass : classes) {
    				String iriCurrentClassString = currentClass.getIRI().toURI().toString();
    				String iriOwlClassString = owlClass.getIRI().toURI().toString();
    				if ( iriCurrentClassString.compareTo(iriOwlClassString) == 0 ) {
    					return currentClass;
    				}
    			}
    			/* OWL API v4*/ 
    			//for (OWLClass currentClass : owlOntology.getClassesInSignature()) {
    			//	if ( owlClass == currentClass ) return currentClass;
    			//}
        		return null;
    		}
    		else {
    			return owlClass;
    		}
    	}
    	
    }

}
