package org.ontoenrich.core.metrics.cpe;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.ontoenrich.core.LexicalEnvironment;
import org.semanticweb.owlapi.model.OWLClass;

public class OWLOntologyCpeMetric {

	private String context;
	private LexicalEnvironment leSource;
	private LexicalEnvironment leTarget;
	private OWLClassCpeMetric cpeMetric; 
	
	public OWLOntologyCpeMetric (String context, LexicalEnvironment leSource, LexicalEnvironment leTarget ) {
		this.context = context;
		this.leSource = leSource;
		this.leTarget = leTarget;
		this.cpeMetric = new OWLClassCpeMetric(this.leSource, this.leTarget);
	}

	public OWLOntologyCpeMetric_Result calculateMetric() {
		List<OWLClassCpeMetric_Result> partialResults = new ArrayList<OWLClassCpeMetric_Result>();
		for (OWLClass owlClass : leSource.owlApiOntology.classesInSignature().collect(Collectors.toList())) {
			// Calculate decompositions for each class
			OWLClassCpeMetric_Result deco = cpeMetric.calculateMetric(context, owlClass);
			if ( (deco != null ) && (deco.getValue() != 0) ) { 
				partialResults.add(deco);
			}
		}
		OWLOntologyCpeMetric_Result result = new OWLOntologyCpeMetric_Result(leSource, leTarget, partialResults); 
		return result;
	}
	
}
