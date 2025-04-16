package org.ontoenrich.core.metrics.modularity;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.semanticweb.owlapi.model.OWLClass;

public class LrModularityDistributionByClasses {
	
	private Map<OWLClass, Set<OWLClass>> mapOfRelatedClasses;
	
	public LrModularityDistributionByClasses(Set<OWLClass> classesOfInterest) {
		this.mapOfRelatedClasses = new HashMap<OWLClass, Set<OWLClass>>();
		for (OWLClass owlClass : classesOfInterest ) {
			this.mapOfRelatedClasses.put(owlClass, new HashSet<OWLClass>() );
		}		
	}

	// GETTERS AND SETTERS 
	
	public Map<OWLClass, Set<OWLClass>> getMapOfRelatedClasses() {
		return mapOfRelatedClasses;
	}

	// TO STRING
	
	@Override
	public String toString() {
		String result = "[";
		for ( OWLClass owlClass : getMapOfRelatedClasses().keySet() ) {
			result += owlClass.getIRI().toString()+","+getMapOfRelatedClasses().get(owlClass).size()+";";
		}
		result += result.substring(0, result.length()-1);
		result += "]";		
		return this.getClass().getName()+"[distribution="+result+"]";
	}

}

