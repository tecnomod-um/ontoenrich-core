package org.ontoenrich.core.metrics.modularity;

import java.text.DecimalFormat;
import java.util.Set;
import org.ontoenrich.core.LexicalRegularity;
import org.semanticweb.owlapi.model.OWLClass;

public class LrModularityMetric_Result {

	private final LexicalRegularity lr;
	private final LrModularityDistributionByClasses modularDistribution;
	
	public LrModularityMetric_Result (LexicalRegularity lr, Set<OWLClass> classesOfInterest) {
		this.lr = lr;
		this.modularDistribution = new LrModularityDistributionByClasses(classesOfInterest);
	}
	
	// GETTERS AND SETTERS
	
	public LexicalRegularity getLr() {
		return lr;
	}
	
	public LrModularityDistributionByClasses getModularDistribution() {
		return modularDistribution;
	}
	
	// OTHER METHODS
	
	public Set<OWLClass> getClassesOfInterest () {
		 return this.modularDistribution.getMapOfRelatedClasses().keySet();
	}
	
	public Double getPercentageOfRelatedClasses(OWLClass owlClassOfInterest) {
		Double relatedClassesDouble = Double.valueOf(modularDistribution.getMapOfRelatedClasses().get(owlClassOfInterest).size());
		Double classesExibitingRegularityDouble = Double.valueOf(lr.idLabelsWhereItAppears.size());
		return relatedClassesDouble/classesExibitingRegularityDouble;
	}
	
	public String getConfigExecutionContext () {
		String result = "";
		result += "classesOfInterest: "+getClassesOfInterest().toString()+"\n";
		return result;
	}
	
	// TOSTRING
	
	@Override
	public String toString() {
		DecimalFormat df = new DecimalFormat("0.00");
		String distributionString = "{";
		for ( OWLClass owlClassOfInterest : modularDistribution.getMapOfRelatedClasses().keySet() ) {
			distributionString += "{"+owlClassOfInterest.getIRI();
			distributionString += "="+df.format(getPercentageOfRelatedClasses(owlClassOfInterest)).toString();
			distributionString += "},";
		}
		distributionString = distributionString.substring(0, distributionString.length()-1);
		distributionString += "}";
		return this.getClass().getName()+"[LR="+getLr().getStrPattern()+", distribution="+distributionString+"]";
	}
	
}
