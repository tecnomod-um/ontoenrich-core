package org.ontoenrich.core;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map.Entry;
import java.util.logging.Logger;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.validator.routines.UrlValidator;
import org.apache.jena.shacl.engine.TargetType;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAnnotation;
import org.semanticweb.owlapi.model.OWLAnnotationAssertionAxiom;
import org.semanticweb.owlapi.model.OWLAnnotationProperty;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyCreationException;
import org.semanticweb.owlapi.model.OWLOntologyManager;

import edu.stanford.nlp.ling.CoreAnnotations.SentencesAnnotation;
import edu.stanford.nlp.ling.CoreAnnotations.TokensAnnotation;
import edu.stanford.nlp.ling.CoreLabel;
import edu.stanford.nlp.pipeline.Annotation;
import edu.stanford.nlp.pipeline.StanfordCoreNLP;
import edu.stanford.nlp.util.CoreMap;

import org.ontoenrich.config.TypeOfDelimiterStrategy;
import org.ontoenrich.config.TypeOfTargetEntity;
import org.ontoenrich.core.lib.Edge;
import org.ontoenrich.core.lib.Node;
import org.ontoenrich.issues.Issue;
import org.ontoenrich.owlapiextension.GetRDFLabel;

public class LexicalEnvironment {
	
	private final static Logger LOGGER = Logger.getLogger(LexicalEnvironment.class.getName());
	
	// Configuration parameters
	private TypeOfTargetEntity targetEntity = null;
	private Boolean caseSensitive = null;
	private TypeOfDelimiterStrategy delimiterStrategy = null;
	List<Character> tokenDelimiters = null;
	private List<String> discardedStopwordsNodes;
	private Boolean includeObsoleteEntities;
	private StanfordCoreNLP nlpPipeline = null;
	
	// Environment variables
	public OWLOntology owlApiOntology = null;
	private HashMap<String, Node> mapOfNodes = new HashMap<String, Node>();
	private HashMap<String, Label> mapOfLabels = new HashMap<String, Label>();
	private HashMap<String, List<Label>> mapOfRepeatedLabels = new HashMap<String, List<Label>>();

	// Issues
	public List<Issue> issues = new ArrayList<Issue>();
	
	public LexicalEnvironment(
			TypeOfTargetEntity targetEntity,
			Boolean caseSensitive, 
			TypeOfDelimiterStrategy delimiterStrategy,
			List<Character> tokenDelimiters,
			String ontologyPathOrURL,
			List<String> discardedStopwordsNodes,
			Boolean includeObsoleteEntities) throws OWLOntologyCreationException, FileNotFoundException, IOException {
		this.targetEntity = targetEntity;
		this.caseSensitive = caseSensitive;
		this.delimiterStrategy = delimiterStrategy;
		this.tokenDelimiters = tokenDelimiters;
		this.discardedStopwordsNodes = discardedStopwordsNodes;
		this.includeObsoleteEntities = includeObsoleteEntities;
		this.loadOntology(ontologyPathOrURL);
		this.initializeLexicalEnvironment();
	}
	
	public LexicalEnvironment(
			TypeOfTargetEntity targetEntity,
			Boolean caseSensitive, 
			TypeOfDelimiterStrategy delimiterStrategy,
			List<Character> tokenDelimiters,
			OWLOntology ontology,
			List<String> discardedStopwordsNodes,
			Boolean includeObsoleteEntities) {
		this.targetEntity = targetEntity;
		this.caseSensitive = caseSensitive;
		this.delimiterStrategy = delimiterStrategy;
		this.tokenDelimiters = tokenDelimiters;
		this.discardedStopwordsNodes = discardedStopwordsNodes;
		this.includeObsoleteEntities = includeObsoleteEntities;
		this.owlApiOntology = ontology;
		this.initializeLexicalEnvironment();
	}

	private Node registerNode(String idNode) throws IllegalArgumentException {

		// Preconditions
		if ((idNode == null) || (idNode.length() == 0)) {
			throw new IllegalArgumentException("El nodo consultado no puede ser null o vacio.");
		}

		// If this node does not exist, we will add to the map of nodes.
		if (!mapOfNodes.containsKey(idNode)) {
			mapOfNodes.put(idNode, new Node(this, idNode));
		}

		return mapOfNodes.get(idNode);

	}

	private int registerLabel(String idLabel, String strLabel) {
		
		// TODO Check if the algorithm fit well with repeated labels
		
		Label label = new Label(idLabel, strLabel);
		this.mapOfLabels.put(idLabel, label);
		
		// Obtain the tokens from the labels...
		List<TokenInfo> tiList = tokenizeFunction(strLabel);
		TokensList splitedLabel = new TokensList();
		for ( TokenInfo ti : tiList ) {
			splitedLabel.add(ti.getNodeStr());
		}
		
		// Check if the label is repeated after tokenization
		List<Label> l = mapOfRepeatedLabels.get(tiList.toString());
		if ( l == null ) {
			l = new LinkedList<Label>();
			mapOfRepeatedLabels.put(tiList.toString(), l);
		}
		l.add(label);
		
		// Add the postagInformation to the Label
		String[] posTagInformation = new String[tiList.size()];
		for ( int i = 0; i < posTagInformation.length; i++ ) {
			posTagInformation[i] = tiList.get(i).getTag();
		}
		
		List<org.ontoenrich.core.NlpAnnotation> postagAnnotations = new ArrayList<org.ontoenrich.core.NlpAnnotation>();
		for (TokenInfo currentToken : tiList ) {
			org.ontoenrich.core.NlpAnnotation postag = new org.ontoenrich.core.NlpAnnotation(currentToken.getBeginIndex(), currentToken.getEndIndex(), currentToken.getNodeStr(), currentToken.getTag());
			postagAnnotations.add(postag);
		}
		label.setNlpAnnotations(postagAnnotations);

		// Cover each token of the label creating nodes and edges...
		for (int currentIndex = 0; currentIndex < splitedLabel.size(); currentIndex++) {

			// Read the words, and add at the end of the label a node null which represents the end of the label.
			String word1 = splitedLabel.get(currentIndex);
			String word2 = "null";
			if (currentIndex < (splitedLabel.size() - 1)) {
				word2 = splitedLabel.get(currentIndex + 1);
			}

			// Create the nodes if they don't exist.
			org.ontoenrich.core.lib.Node n1 = this.mapOfNodes.get(word1);
			if (n1 == null) {
				n1 = this.registerNode(word1);
			}
			org.ontoenrich.core.lib.Node n2 = this.mapOfNodes.get(word2);
			if (n2 == null) {
				n2 = this.registerNode(word2);
			}

			// Register an edge between both nodes.
			n1.addEdge(n2, idLabel, currentIndex + 1);
			
			// Register the pos-tag information if any
			if ( posTagInformation != null ) {
				n1.registerPosTaggInformation(posTagInformation[currentIndex], label);
			}
			
			// Register the information of the token in current label
			n1.addTokenInfor(new TokenInfo(
					((org.ontoenrich.core.NlpAnnotation)postagAnnotations.get(currentIndex)).getLemma(), 
					((org.ontoenrich.core.NlpAnnotation)postagAnnotations.get(currentIndex)).getTag(), 
					((org.ontoenrich.core.NlpAnnotation)postagAnnotations.get(currentIndex)).getBeginPosition(),
					((org.ontoenrich.core.NlpAnnotation)postagAnnotations.get(currentIndex)).getEndPosition()), label);
		}

		return 0;
	}

	private void loadOntology(
				String ontologyPathOrUrl)
				throws OWLOntologyCreationException, FileNotFoundException,
				IOException {

			// Create the manager and set the mapping between the URIs...
    		OWLOntologyManager manager = OWLManager.createOWLOntologyManager();
        	if ((new UrlValidator()).isValid(ontologyPathOrUrl) ) {
        		IRI iri = IRI.create(ontologyPathOrUrl);
        		this.owlApiOntology = manager.loadOntologyFromOntologyDocument(iri);
        	}
        	else {
        		File file = new File(ontologyPathOrUrl);
        		this.owlApiOntology =  manager.loadOntologyFromOntologyDocument(file);
        	}
	}

	private Integer initializeLexicalEnvironment() {
		// Define a variable that codifies the current label that has been read
		// and the total number of labels read.
		String currentStrLabel;
		Integer numberOfLabelsRead = 0;
		
		//TODO Not consider obsolete classes?
		for (OWLClass owlClass : owlApiOntology.classesInSignature().collect(Collectors.toList())) {
			
			// Check if the class is obsolete
			Boolean isObsoleteClass = false;
			for (OWLAnnotationAssertionAxiom axiom : this.owlApiOntology.getAnnotationAssertionAxioms(owlClass.getIRI())) {
	            if (axiom.getProperty().getIRI().toString().equals("http://www.w3.org/2000/01/rdf-schema#deprecated")) {
	                if (axiom.getValue().toString().equals("true")) {
	                    isObsoleteClass = true;
	                }
	            }
	        }

			if ( ( ! isObsoleteClass ) || ( isObsoleteClass && includeObsoleteEntities ) ) { 
			
				switch (targetEntity) {
					// TODO Generalize to specify the type of annotation to consider
					case CLASS_RDF_LABELS:
						currentStrLabel = GetRDFLabel.execute(owlApiOntology, owlClass, this.issues);
						if ( currentStrLabel != null ) {
							numberOfLabelsRead++;
							registerLabel(owlClass.getIRI().toURI().toString(), currentStrLabel);
						}
						break;
					case CLASS_NAME_URI_FRAGMENT:
						numberOfLabelsRead++;
						// Register the label and add in case to be repeated
						String className = owlClass.getIRI().toURI().getFragment();
						registerLabel(owlClass.toString(), className);
						break;
				}

			}
		}
		
		return numberOfLabelsRead;
	}
	
	public Label getLabelById(String idLabel) {
		return this.mapOfLabels.get(idLabel);
	}

	public Set<Label> getLabelByStr(String strLabel) {
		
		// Step 1: apply tokenize function
		List<TokenInfo> tiList = tokenizeFunction(strLabel.trim());
				
		// Step 2: check if the label exists
		TokensList splitedLabel = new TokensList();
		for ( TokenInfo ti : tiList ) {
			splitedLabel.add(ti.getNodeStr());
		}
		return this.checkIfLabelExists_Rec(TokensList.asStringArray(splitedLabel), 0, null);
	}

	private Set<Label> checkIfLabelExists_Rec(String[] nodesOfLabel, Integer index, Set<String> idCurrentLabels) {

		// BASE CASE 0: the first invocation the algorithm needs to initialize
		// the variable that contains current labels.
		if (index == 0) {
			idCurrentLabels = new HashSet<String>();
			// Initialize with the ids of labels that are not input...
			Node firstNode = this.mapOfNodes.get(nodesOfLabel[index]);
			if (firstNode == null) {
				return null;
			}
			idCurrentLabels.addAll(firstNode.getIdsByFirstWord());
			// If there is none label then return null
			if (idCurrentLabels.size() == 0)
				return null;
		}

		// BASE CASE 1: if currentLabels is empty and the algorithm is not in
		// the initial node, then it will finish returning an empty set.
		if ((idCurrentLabels.isEmpty()) && (index > 0)) {
			return null;
		}

		// BASE CASE 2: if the algorithm arrives to the last node plus one
		// (because of the null last node), then return that it is a sentence.
		if ((index == nodesOfLabel.length) && (idCurrentLabels.size() == 1)) {
			Iterator<String> it = idCurrentLabels.iterator();
			Set<Label> result = new HashSet<Label>();
			while ( it.hasNext() ) {
				result.add(this.mapOfLabels.get(it.next()));
			}
			return result;
		}

		// BASE CASE 2: if the algorithm arrives to the last node plus one
		// (because of the null last node), then return that it is a sencente.
		if ((index == nodesOfLabel.length) && (idCurrentLabels.size() > 1)) {
			//System.out.println("Etiqueta que aparece dos veces.."+ nodesOfLabel);
			Iterator<String> it = idCurrentLabels.iterator();
			Set<Label> result = new HashSet<Label>();
			while ( it.hasNext() ) {
				result.add(this.mapOfLabels.get(it.next()));
			}
			return result;
		}

		// BASE CASE 3: if next edge does not exit and the algorithm is not at
		// the end of a label, it will return an empty set too. To know this, the
		// algorithm will try to navigate to the next node first. It is worth to
		// point out that if the algorithm is in the last word, it will navigate
		// to the null node, which represents the end of a label.
		String strNextNode;
		if (index == (nodesOfLabel.length - 1)) {
			strNextNode = "null";
		} else {
			strNextNode = nodesOfLabel[index + 1];
		}
		Node initialNode = this.mapOfNodes.get(nodesOfLabel[index]);
		Edge edge = initialNode.getEdgeByDestinyNode(strNextNode);
		if (edge == null) {
			return null;
		}

		// RECURSIVE CASE: the algorithm navigates across the edge that arrive
		// to the next node and filters out the set of current labels with those that
		// belong to the new node and the index where its appear is 'index+1'.
		// In this way, the algorithm discards labels that are not consecutive.
		// Be careful with a specially case, if the algorithm is in the first
		// node the intersection does not exist and it considers all the edges
		// following the normal progress.
		if ((index == 0) && (strNextNode.compareToIgnoreCase("null") != 0)) {
			return this.checkIfLabelExists_Rec(nodesOfLabel, index + 1, edge.getLabelsFilteringByIndex(index + 1));
		}
		idCurrentLabels.retainAll(edge.getLabelsFilteringByIndex(index + 1));
		return this.checkIfLabelExists_Rec(nodesOfLabel, index + 1, idCurrentLabels);

	}

	public LinkedList<LexicalRegularity> searchAllPatterns(Integer coverageMinNumLabels) {

		// Define the variable that contains all the patterns.
		LinkedList<LexicalRegularity> listOfPatterns = new LinkedList<LexicalRegularity>();

		// We order the lengths array and extract the patterns until receive 0 as result.
		for (Integer currentLength : this.getLengthsOfAnalysis()) {
			for (String idCurrentNode : this.mapOfNodes.keySet()) {
				listOfPatterns.addAll(mapOfNodes.get(idCurrentNode).searchPatterns(currentLength, coverageMinNumLabels));
			}
		}
		
		return listOfPatterns;

	}

	public boolean isInTokenList(Node currentNode, TokensList tokensList) {

		// Base case, if the list is empty, then return true.
		if (tokensList.size() == 0) {
			return true;
		}

		// If currentNode is null, initilize the variable... else, navigate from the initial...
		if (currentNode == null) {
			currentNode = this.mapOfNodes.get(tokensList.removeFirst());
		} else {
			Edge currentEdge = currentNode.getEdgeByDestinyNode(tokensList.removeFirst());
			currentNode = null;
			if (currentEdge != null) {
				currentNode = currentEdge.destinationNode;
			}
		}

		if (currentNode == null) {
			return false;
		}

		// Continue the search of tokens...
		return isInTokenList(currentNode, tokensList);

	}

	public boolean isALabel(TokensList tokensList) {

		String[] tokenList = new String[tokensList.size()];
		for (int i = 0; i < tokenList.length; i++) {
			tokenList[i] = tokensList.get(i);
		}

		return (this.checkIfLabelExists_Rec(tokenList, 0, null) != null);

	}
	
	public Set<Label> getLabel(TokensList tokensList) {	
		String[] tl = new String[tokensList.size()];
		for ( int i = 0; i < tokensList.size(); i++ ) {
			tl[i] = tokensList.get(i);
		}
		return this.checkIfLabelExists_Rec(tl, 0, null);
	}
	
	public Set<Label> getLabel(LexicalRegularity p) {
		TokensList tl = new TokensList(p.getStrPattern().split(" "));
		return getLabel(tl);
	}

	public LinkedList<Integer> getLengthsOfAnalysis() {

		LinkedList<Integer> listResult = new LinkedList<Integer>();

		for (int i = 1; i <= getMaxLengthOfLabels(); i++) {
			listResult.add(i);
		}

		return listResult;

	}
	
	public String generatePosTagsFromTheGraph (TokensList tokens, HashSet<Label> labelsWhereItAppears) {

		String result = "";
		for ( String token : tokens ) {
			String tokenTags = "";
			Node node = mapOfNodes.get(token);
			if ( node != null ) {
				for ( String postag : node.getPosTagInformation().keySet() ) {
					@SuppressWarnings("unchecked")
					HashSet<Label> labels = (HashSet<Label>) node.getPosTagInformation().get(postag).clone();
					labels.retainAll(labelsWhereItAppears);
					if ( ! labels.isEmpty() ) {
						tokenTags = "("+postag+","+labels.size()+")"+","+tokenTags;
					}
				}
				if ( tokenTags.length() == 0 ) {
					tokenTags = "NOCALCULATED";
				}
				else {
					tokenTags = tokenTags.substring(0, tokenTags.length()-1);	
				}
				
			}
			result += "{"+tokenTags+"} ";
		}
		
		return result;
		
	}

	public LexicalRegularity registerAPattern(String strPattern, HashSet<Label> labelsWhereItAppears) {

		Boolean isAClass = false;
		if (this.getLabelByStr(strPattern) != null) {
			isAClass = true;
		}
		
		TokensList tokens = new TokensList(strPattern.split(" "));
		String postag = this.generatePosTagsFromTheGraph(tokens, labelsWhereItAppears);

		return new LexicalRegularity(this.owlApiOntology.getOntologyID().getOntologyIRI().get().toURI() ,strPattern, labelsWhereItAppears, isAClass, postag);
	}

	public List<TokenInfo> tokenizeFunction(String strLabel) {
		
		// Define the returned element...
		List<TokenInfo> result = null;
		
		// Depending of the type of delimiter strategy we split the string to register...
		switch (delimiterStrategy) {
		case CHARACTER_TOKENS_DELIMITER_LIST:
			
			// If the analysis is case sensitive we translate all to lower characters.
			if (!caseSensitive) {
				strLabel = strLabel.toLowerCase();
			}

			// Split the sentence by each delimiter
			strLabel = new String(strLabel);
			for ( Character token : tokenDelimiters ) {
				strLabel = strLabel.replace(token, ' ');
			}
			TokensList tokens = new TokensList(strLabel.split(" "));
			
			// Remove empty tokens and store the reference indexes
			result = generateTokenizeInfoList(tokens);

			break;
		case STANFORD_NLP_TOKENIZER_AND_LEMMAS:
			
			if ( tokenDelimiters != null ) {
				throw new IllegalStateException("If STANFORD strategy is selected, tokenDelimiters parameter must be null.");
			}
			
			// TODO Problem with the dependency. It must be solved.
			
			// If the analysis is case sensitive we translate all to lower characters.
			if (!caseSensitive) {
				strLabel = strLabel.toLowerCase();
			}
			
			result = new LinkedList<TokenInfo>();
			
			// Source: http://nlp.stanford.edu/software/corenlp.shtml
			// ----------------------
		    List<CoreMap> sentences = getSentences(strLabel);
		    
		    for(CoreMap sentence: sentences) {
		    	for (CoreLabel token : sentence.get(TokensAnnotation.class) ) {
		    		// Lemma information
		    		if ( ! token.lemma().isEmpty() ) {
		    			String tag = token.tag();		    			
		    			result.add(new TokenInfo(token.lemma(), tag, token.beginPosition(), token.endPosition()));
		    		}
		    	}
		    }

		    break;
		}

		// STEP 2: remove the nodes that match with discardedStopwordsNodes
		Iterator<TokenInfo> it = result.iterator();
		while ( it.hasNext() ) {
			TokenInfo token = it.next();
			if ( discardedStopwordsNodes != null ) {
				for ( String stopword : discardedStopwordsNodes) {
					if ( ! caseSensitive ) {
						if ( stopword.compareToIgnoreCase(token.getNodeStr()) == 0 ) {
							it.remove();
						}
					}
					else {
						if ( stopword.compareTo(token.getNodeStr()) == 0 ) {
							it.remove();
						}
					}
				}
				
			}
		}
		
		// STEP 2.1: remove punctuation symbols
		HashSet<String> punctuationSymbols = new HashSet<String>();
		punctuationSymbols.add(",");
		punctuationSymbols.add(".");
		punctuationSymbols.add(";");
		punctuationSymbols.add(":");
		punctuationSymbols.add("?");
		punctuationSymbols.add("!");
		punctuationSymbols.add("(");
		punctuationSymbols.add(")");
		punctuationSymbols.add("[");
		punctuationSymbols.add("]");
		punctuationSymbols.add("\"");
		for (TokenInfo token : result) {
			String str = token.getNodeStr();
			// Remove punctuation symbols at the begining
			while ( ( ! str.isEmpty() ) && punctuationSymbols.contains(str.substring(0, 1)) ) {
				str = str.substring(1, str.length());
			}
			// Remove punctuation symbols at the end
			while ( ( ! str.isEmpty() ) && punctuationSymbols.contains(str.substring(str.length()-1, str.length())) ) {
				str = str.substring(0, str.length()-1);
			}
			token.setNodeStr(str);
		}
		
		// STEP 3: remove empty tokens
		String errorTokens = "";
		it = result.iterator();
		while ( it.hasNext() ) {
			TokenInfo token = it.next();
			if ( token.getNodeStr().trim().length() == 0 ) {
				it.remove();
				errorTokens = errorTokens + strLabel + ",";
			}
		}
		if (errorTokens.length() > 0) {
			LOGGER.warning(String.format("Label '%s' has %d untokenizable tokens", strLabel, errorTokens.length()));
		}

		return result;

	}
	
	// TODO In the project there are some parts were the TokensList Object could be used.
	public Set<String> getLabelsThatExhitibTokens(TokensList tokensList) {		
		return this.getLabelsThatExhitibTokens_Rec(tokensList, 0, null);
	}
	
	private Set<String> getLabelsThatExhitibTokens_Rec(TokensList nodesOfLabel, Integer index, Set<String> idCurrentLabels) {

		// BASE CASE 0: the first invocation the algorithm needs to initialize
		// the variable that contains current labels.
		if (index == 0) {
			idCurrentLabels = new HashSet<String>();
			// Initialize with the ids of labels that are not input...
			Node firstNode = this.mapOfNodes.get(nodesOfLabel.get(index));
			if (firstNode == null) {
				return null;
			}
			idCurrentLabels.addAll(firstNode.getIds());
			// If there is none label then return null
			if (idCurrentLabels.size() == 0)
				return null;
		}

		// BASE CASE 1: if currentLabels is empty and the algorithm is not in
		// the initial node, then it will finish returning an empty set.
		if ((idCurrentLabels.isEmpty()) && (index > 0)) {
			return null;
		}

		// BASE CASE 2: if the algorithm arrives to the last node plus one (because
		// of the null last node), then return that it is a sentence.
		if ((index == nodesOfLabel.size()) && (idCurrentLabels.size() > 1)) {
			return idCurrentLabels;
		}

		// BASE CASE 3: if next edge does not exit and the algorithm is not at
		// the end of a label, it will return an empty set too. To know this, the
		// algorithm will try to navigate to the next node first. It is worth to
		// point out that if the algorithm is in the last word, it will navigate
		// to the null node, which represents the end of a label.
		String strNextNode;
		if (index == (nodesOfLabel.size() - 1)) {
			return idCurrentLabels;
		} else {
			strNextNode = nodesOfLabel.get(index + 1);
		}
		Node initialNode = this.mapOfNodes.get(nodesOfLabel.get(index));
		Edge edge = initialNode.getEdgeByDestinyNode(strNextNode);
		if (edge == null) {
			return null;
		}

		// RECURSIVE CASE: the algorithm navigates across the edge that arrive
		// to the next node and filters the set of current labels with those that
		// belong to the new node and the index where its appear is 'index+1'.
		// In this way, the algorithm discards labels that are not consecutive.
		// Be careful with an specially case, if the algorithm is in the first
		// node the intersection does not exist and it considers all the edges
		// following the normal progress.

		if ((index == 0) && (strNextNode.compareToIgnoreCase("null") != 0)) {
			return this.getLabelsThatExhitibTokens_Rec(nodesOfLabel, index + 1,
					edge.getLabels());
		}
		idCurrentLabels.retainAll(edge.getLabels());
		return this.getLabelsThatExhitibTokens_Rec(nodesOfLabel, index + 1, idCurrentLabels);
	}

	private List<TokenInfo> generateTokenizeInfoList (TokensList tokens) {
		
		List<TokenInfo> result = new LinkedList<TokenInfo>();
		
		// Remove empty tokens and store the reference indexes
		Iterator<String> it = tokens.iterator();
		int beginIndex = 0, endIndex;
		while ( it.hasNext() ) {
			String token = it.next();
			endIndex = beginIndex + token.length();
			if ( ! token.trim().isEmpty() ) {
				TokenInfo tokenInfor = new TokenInfo(token.trim(), null, beginIndex, endIndex);
				
				result.add(tokenInfor);
			}
			beginIndex = endIndex+1+1;
		}
		
		return result;
		
	}
	
	private List<CoreMap> getSentences (String text) {
		if (nlpPipeline == null) {
			Properties stanfordNlpProps = new Properties();
			// stanfordNlpProps.put("pos.model",
			// "config/taggers/english-left3words-distsim.tagger");
			stanfordNlpProps.put("annotators", "tokenize, ssplit, pos, lemma");
			nlpPipeline = new StanfordCoreNLP(stanfordNlpProps);
		}

		Annotation document = new Annotation(text);
		nlpPipeline.annotate(document);
		return document.get(SentencesAnnotation.class);
	}
	
	private Integer getMaxLengthOfLabels () {
		Integer r = 0;
		for ( Entry<String, Label> e : this.mapOfLabels.entrySet() ) {
			int s = tokenizeFunction(e.getValue().getStrLabel()).size();
			if ( s > r ) {
				r = s;
			}
		}
		return r;
	}
	
	public String getConfigExecutionContext () {
		String result = "";
		result += "OntologyId=";
		if ( owlApiOntology.getOntologyID().getOntologyIRI().isPresent() ) {
			result += owlApiOntology.getOntologyID().getOntologyIRI().get().toURI()+"\n";
		}
		else {
			result += "null"+"\n";
		}
		result += "OntologyIdVersion=";
		//OWLOntologyID var1 = owlApiOntology.getOntologyID();
		//Optional<IRI> var2 = var1.getVersionIRI().isEmpty();
		if ( owlApiOntology.getOntologyID().getVersionIRI().isPresent() ) {
			result += owlApiOntology.getOntologyID().getVersionIRI().get().toURI()+"\n";
		}
		else {
			result += "null"+"\n";
		}
		result += "TypeOfTargetEntity="+targetEntity+"\n";
		result += "CaseSensitive="+caseSensitive+"\n";
		result += "DelimiterStrategy="+delimiterStrategy+"\n";
		result += "StopWords="+discardedStopwordsNodes;
		return result;
	}
	
	// GETTERS AND SETTERS
	
	public TypeOfTargetEntity getTypeOfTargetEntity() {
		return targetEntity;
	}
	
	public Boolean getCaseSensitive() {
		return caseSensitive;
	}

	public TypeOfDelimiterStrategy getDelimiterStrategy() {
		return delimiterStrategy;
	}

	public List<Character> getTokenDelimiters() {
		return tokenDelimiters;
	}
	
	public List<String> getDiscardedStopwordsNodes() {
		return discardedStopwordsNodes;
	}
	
	public Boolean getIncludeObsoleteEntities() {
		return includeObsoleteEntities;
	}
	
}

