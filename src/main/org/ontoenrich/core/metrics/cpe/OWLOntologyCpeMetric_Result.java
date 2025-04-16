package org.ontoenrich.core.metrics.cpe;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.math3.stat.descriptive.moment.Mean;
import org.apache.commons.math3.stat.descriptive.rank.Max;
import org.apache.commons.math3.stat.descriptive.rank.Median;
import org.apache.commons.math3.stat.descriptive.rank.Min;
import org.apache.commons.math3.stat.descriptive.rank.Percentile;
import org.ontoenrich.core.LexicalEnvironment;

public class OWLOntologyCpeMetric_Result {

	private LexicalEnvironment sourceLE = null;
	private LexicalEnvironment targetLe = null;
	private List<OWLClassCpeMetric_Result> metricsByClasses = null;
	
	public OWLOntologyCpeMetric_Result (LexicalEnvironment sourceLE, LexicalEnvironment targetLe, List<OWLClassCpeMetric_Result> metricsByClasses) {
		this.sourceLE = sourceLE;
		this.targetLe = targetLe;
		this.metricsByClasses = metricsByClasses;
	}
		
	// Main value
	
	public Double getValue() {
		return getMedian();
	}
		
	// Other values
	
	private ArrayList<Double> getDoubleArray () {
		ArrayList<Double> arrayList = new ArrayList<Double>();
		for ( OWLClassCpeMetric_Result owlClassCpeMetric_Result : getMetricsByClasses() ) {
			arrayList.add(owlClassCpeMetric_Result.getValue());
		}
		return arrayList;
	}
	
	public Double getMin() {
		return new Min().evaluate(getDoubleArray().stream().mapToDouble(i -> i).toArray());
	}
		
	public Double get1stQu() {
		return new Percentile(0.25).evaluate(getDoubleArray().stream().mapToDouble(i -> i).toArray());
	}
		
	public Double getMedian() {
		return new Median().evaluate(getDoubleArray().stream().mapToDouble(i -> i).toArray());
	}
		
	public Double getMean() {
		return new Mean().evaluate(getDoubleArray().stream().mapToDouble(i -> i).toArray());
	}
		
	public Double get3rdQu() {
		return new Percentile(0.75).evaluate(getDoubleArray().stream().mapToDouble(i -> i).toArray());
	}
		
	public Double getMax() {
		return new Max().evaluate(getDoubleArray().stream().mapToDouble(i -> i).toArray());
	}
	
	// GETTERS AND SETTERS

	public LexicalEnvironment getSourceLE() {
		return sourceLE;
	}
	
	public LexicalEnvironment getTargetLe() {
		return targetLe;
	}
	
	public List<OWLClassCpeMetric_Result> getMetricsByClasses() {
		return metricsByClasses;
	}
	
	// TO STRING
	
	public String toString() {
		String result = "";
		result += "Source Ontology: "+getSourceLE().owlApiOntology.getOntologyID().getOntologyIRI()+"\n";
		result += "Target Ontology: "+getTargetLe().owlApiOntology.getOntologyID().getOntologyIRI()+"\n";
		result += "\t"+"Metric value: "+getValue();
		result += "\n";
		return result;
	}
	
}
