package org.ontoenrich.core.metrics.cpe;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.ontoenrich.core.Label;
import org.ontoenrich.core.LexicalEnvironment;
import org.ontoenrich.core.TokenInfo;
import org.ontoenrich.core.TokensList;
import org.ontoenrich.owlapiextension.GetOWLClass;
import org.ontoenrich.owlapiextension.GetRDFLabel;
import org.semanticweb.owlapi.model.OWLClass;

public class OWLClassCpeMetric {

	private LexicalEnvironment leSource;
	private LexicalEnvironment leTarget;
	
	public OWLClassCpeMetric (LexicalEnvironment leSource, LexicalEnvironment leTarget ) {
		this.leSource = leSource;
		this.leTarget = leTarget;
	}

	public OWLClassCpeMetric_Result calculateMetric(String context, OWLClass owlClass) {

		// Obtain the token decomposition
		String label = GetRDFLabel.execute(leSource.owlApiOntology, owlClass, leSource.issues);
		
		if ( label != null ) {
			
			List<TokenInfo> tokens = leSource.tokenizeFunction(label);

			// Generate the object with the CPE metric
			OWLClassCpeMetric_Result result = new OWLClassCpeMetric_Result(owlClass, context, leSource, leTarget, tokens);

			// Generate the combinations
			TokensList tokensList = new TokensList();
			for ( int i = 0; i < tokens.size(); i++ ) {
				TokenInfo token = tokens.get(i);
				tokensList.add(token.getNodeStr());
			}
			Iterator<TokensList> itTokensCombinations = generateSubsequenceCombinations(tokensList).iterator();

			// Search the mapping of each combination
			while ( itTokensCombinations.hasNext() ) {
				TokensList tokenCombination = itTokensCombinations.next();
				Set<Label> foundedLabel = leTarget.getLabel(tokenCombination);
				if ( foundedLabel != null ) {
					// Calculate the tokens with the mapping
					Set<Integer> tokensMappedIndexes = getIndexesOfMappedTokenSet(tokens, tokenCombination);
					// Register the mappings
					for ( Label l : foundedLabel ) {
						if ( l.getIdLabel().compareTo(owlClass.getIRI().toString()) != 0 ) {
							result.addClassMapped(GetOWLClass.execute(leTarget.owlApiOntology, l.getIdLabel(), true), tokensMappedIndexes);
						}	
					}
				}	
			}
			
			return result;
			
		}
		
		return null;
		
	}
		
	private Set<Integer> getIndexesOfMappedTokenSet(List<TokenInfo> sourceTokens, TokensList mappedTokens) {
				
		for ( int i = 0; i < sourceTokens.size(); i++ ) {
			boolean mapped = true;
			for ( int j = 0; j < mappedTokens.size(); j++ ) {
				if ( sourceTokens.get(i+j).getNodeStr().compareTo(mappedTokens.get(j)) != 0 ) {
					mapped = false;
				}
			}
			if ( mapped ) {				
				Set<Integer> result = new HashSet<Integer>();
				for (int j = 0; j < mappedTokens.size(); j++ ) {
					result.add(i+j);
				}
				return result;
			}
		}
		
		return null;
	}
	
	private Set<TokensList> generateSubsequenceCombinations(TokensList sequenceOfTokens) {

		HashSet<TokensList> result = new HashSet<TokensList>();

		for (int i = 0; i < sequenceOfTokens.size(); i++) {
			int currentLength = sequenceOfTokens.size() - i;
			while (currentLength > 0) {
				TokensList tl = new TokensList();
				for (int j = 0; j < currentLength; j++) {
					tl.add(sequenceOfTokens.get(j + i));
				}
				result.add(tl);
				currentLength--;
			}
		}

		return result;

	}



	
}
