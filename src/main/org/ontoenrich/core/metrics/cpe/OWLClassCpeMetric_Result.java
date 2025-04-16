package org.ontoenrich.core.metrics.cpe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.ontoenrich.core.LexicalEnvironment;
import org.ontoenrich.core.TokenInfo;
import org.ontoenrich.owlapiextension.GetRDFLabel;
import org.semanticweb.owlapi.model.OWLClass;

public class OWLClassCpeMetric_Result {

	private OWLClass sourceClass = null;
	private String context = null;
	private LexicalEnvironment leSource;
	private LexicalEnvironment leTarget;
	private List<TokenInfo> sourceClassTokens = null;
	private HashMap<OWLClass, List<Set<Integer>>> classesMapped = null; 
	
	public OWLClassCpeMetric_Result (OWLClass sourceClass, String context, LexicalEnvironment leSource, LexicalEnvironment leTarget, List<TokenInfo> sourceClassTokens) {
		this.sourceClass = sourceClass;
		this.context = context;
		this.leSource = leSource;
		this.leTarget = leTarget;
		this.sourceClassTokens = sourceClassTokens;
		this.classesMapped = new HashMap<OWLClass, List<Set<Integer>>>();
	}
	
	public void addClassMapped (OWLClass mappedClass, Set<Integer> tokensMappedIndexes ) {
		if ( ! classesMapped.containsKey(mappedClass) ) {
			this.classesMapped.put(mappedClass, new ArrayList<Set<Integer>>());
		}
		this.classesMapped.get(mappedClass).add(tokensMappedIndexes);
	} 
	
	// Metric value
	
	public Double getValue() {
		HashMap<Integer, Boolean> mappingHashMap = new HashMap<Integer, Boolean>();
		for ( int i = 0; i < sourceClassTokens.size(); i++ ) {
			mappingHashMap.put(i, false);
		}
		Iterator<OWLClass> itMapKeys = classesMapped.keySet().iterator();
		while (itMapKeys.hasNext() ) {
			List<Set<Integer>> localIndexesMappedList = classesMapped.get(itMapKeys.next());
			for ( int i = 0; i < localIndexesMappedList.size(); i++ ) {
				for (Integer index : localIndexesMappedList.get(i)) {
					if (mappingHashMap.get(index) == false ) {
						mappingHashMap.put(index, true);
					}
				}
			}
		}
		// Calculate the metric
		Iterator<Integer> itKeysMappingHashMap = mappingHashMap.keySet().iterator();
		Double countMappedTokens = 0.0;
		while (itKeysMappingHashMap.hasNext() ) {
			if ( mappingHashMap.get(itKeysMappingHashMap.next()) == true ) {
				countMappedTokens++;
			}
		}

		return countMappedTokens/sourceClassTokens.size();
	}
	
	// GETTERS AND SETTERS

	public String getContext() {
		return context;
	}
	
	public LexicalEnvironment getLeSource() {
		return leSource;
	}
	
	public LexicalEnvironment getLeTarget() {
		return leTarget;
	}
	
	public OWLClass getSourceClass() {
		return sourceClass;
	}
	
	public HashMap<OWLClass, List<Set<Integer>>> getClassesMapped() {
		return classesMapped;
	}
	
	// TO STRING
	
	public String toString(LexicalEnvironment leSource, LexicalEnvironment leTarget) {
		String result = "";
		result += getSourceClass()+" - "+GetRDFLabel.execute(leSource.owlApiOntology, getSourceClass(), leSource.issues ) + "\n";
		result += "\t"+"Metric value: "+getValue();
		result += "\n";
		HashMap<OWLClass, List<Set<Integer>>> cpe_Condition1Result = this.getClassesMapped();
		Set<OWLClass> keys_cpe_Condition1Result = cpe_Condition1Result.keySet();
		if ( ! keys_cpe_Condition1Result.isEmpty() ) {
			Iterator<OWLClass> it_cpe_Condition1Result = keys_cpe_Condition1Result.iterator();
			while ( it_cpe_Condition1Result.hasNext() ) {
				OWLClass oc = it_cpe_Condition1Result.next();
				result += "\t"+oc+" - "+GetRDFLabel.execute(leTarget.owlApiOntology, oc, leSource.issues);
				List<Set<Integer>> mapping = cpe_Condition1Result.get(oc);
				for ( int i = 0; i < mapping.size() ; i++ ) {
					result += " - "+mapping;
				}
				result += "\n";
			}
		}
		return result;
	}
	
}
