package org.ontoenrich.owlapiextension;

import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLDataFactory;
import org.semanticweb.owlapi.model.OWLOntology;

public class GetOWLClassIRIObject {

	/**
	 * Get the OWLClass object from a string that contains the IRI of the class.
	 * 
	 * @param owlOntology Ontology that contain the class
	 * @param classIRI String with the IRI of the class
	 * 
	 * @return OWLClass of the classIRI input
	 */
    public static OWLClass execute( OWLOntology owlOntology, String classIRI ) {  
    	OWLDataFactory factory = owlOntology.getOWLOntologyManager().getOWLDataFactory();
        OWLClass classConcept = factory.getOWLClass(IRI.create(classIRI));
        return classConcept;
    }
	
}
