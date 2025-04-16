package org.ontoenrich.core.metrics.modularity;

import java.util.Set;

import org.ontoenrich.core.Label;
import org.ontoenrich.core.LexicalRegularity;
import org.ontoenrich.owlapiextension.GetOWLClass;
import org.ontoenrich.owlapiextension.IsAnAssertedAncestor;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLOntology;


public class LrModularityMetric {

	private OWLOntology owlOntology;
	private Set<OWLClass> classesOfInterest;
		
	public LrModularityMetric (OWLOntology owlOntology, Set<OWLClass> classesOfInterest) {
		this.owlOntology = owlOntology;
		this.classesOfInterest = classesOfInterest;
	}
		
	public LrModularityMetric_Result calculateMetric(LexicalRegularity lr) throws Exception {
		
		// Create the object to calculate the metric
		LrModularityMetric_Result modularDistribution = getModularDistribution(lr);
		
		return modularDistribution;
		
	}
	
	public LrModularityMetric_Result getModularDistribution(LexicalRegularity lr) {

		// Create the set that contain the results for the distribution
		LrModularityMetric_Result result = new LrModularityMetric_Result(lr, classesOfInterest);
			
		for ( Label currentLabel : lr.idLabelsWhereItAppears ) {

			// Retrieve the class of the label...			
			OWLClass currentLabelClass = GetOWLClass.execute(owlOntology, currentLabel.getIdLabel(), true);
			if (currentLabelClass == null ) { throw new IllegalArgumentException("The class <"+currentLabel.getIdLabel()+"> is in the lexical analysis but not in the ontology. Maybe the ontology loaded is not the same that which was used in the lexical analysis."); }
			
			// We explore if this class is an asserted descendant of each of the targetClasses
			for ( OWLClass currentTargetClass : classesOfInterest ) {
				if ( IsAnAssertedAncestor.execute(owlOntology, currentLabelClass, currentTargetClass) ) {
					result.getModularDistribution().getMapOfRelatedClasses().get(currentTargetClass).add(currentLabelClass);
				}
			}
		}
			
		return result;
		
	}

}
