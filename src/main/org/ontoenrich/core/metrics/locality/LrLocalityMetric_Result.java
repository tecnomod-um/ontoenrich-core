package org.ontoenrich.core.metrics.locality;

import org.apache.commons.math3.stat.descriptive.moment.Mean;
import org.apache.commons.math3.stat.descriptive.rank.Max;
import org.apache.commons.math3.stat.descriptive.rank.Median;
import org.apache.commons.math3.stat.descriptive.rank.Min;
import org.apache.commons.math3.stat.descriptive.rank.Percentile;
import org.ontoenrich.core.LexicalRegularity;

public class LrLocalityMetric_Result {

	private final LexicalRegularity lr;
	private final LrLocalityDistanceMatrix distanceMatrixOfUris;
	private final String configExecutionContext;
	
	public LrLocalityMetric_Result (LexicalRegularity lr, LrLocalityDistanceMatrix distanceMatrixOfUris, String configExecutionContext) {
		this.lr = lr;
		this.distanceMatrixOfUris = distanceMatrixOfUris;
		this.configExecutionContext = configExecutionContext;
	}
	
	// Main value
	
	public Double getValue() {
		return getMedian();
	}
	
	// Other values
	
	public Double getMin() {
		return new Min().evaluate(distanceMatrixOfUris.toDoubleArray().stream().mapToDouble(i -> i).toArray());
	}
	
	public Double get1stQu() {
		return new Percentile(0.25).evaluate(distanceMatrixOfUris.toDoubleArray().stream().mapToDouble(i -> i).toArray());
	}
	
	public Double getMedian() {
		return new Median().evaluate(distanceMatrixOfUris.toDoubleArray().stream().mapToDouble(i -> i).toArray());
	}
	
	public Double getMean() {
		return new Mean().evaluate(distanceMatrixOfUris.toDoubleArray().stream().mapToDouble(i -> i).toArray());
	}
	
	public Double get3rdQu() {
		return new Percentile(0.75).evaluate(distanceMatrixOfUris.toDoubleArray().stream().mapToDouble(i -> i).toArray());
	}
	
	public Double getMax() {
		return new Max().evaluate(distanceMatrixOfUris.toDoubleArray().stream().mapToDouble(i -> i).toArray());
	}
	
	// GETTERS AND SETTERS
	
	public LexicalRegularity getLr() {
		return lr;
	}
	
	public LrLocalityDistanceMatrix getDistanceMatrixOfUris() {
		return distanceMatrixOfUris;
	}
	
	public String getConfigExecutionContext() {
		return configExecutionContext;
	}
	
	// TOSTRING
	
	@Override
	public String toString() {
		return this.getClass().getName()+"[LR="+getLr().getStrPattern()+", metricValue="+getValue()+", Sumarry=[Min.: "+getMin()+", 1st Qu.: "+get1stQu()+", Median: "+getMedian()+", Mean: "+getMean()+", 3rd Qu.: "+get3rdQu()+", Max.: "+getMax()+"]";
	}
	
}
