package org.ontoenrich.core.lib;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import org.ontoenrich.core.Label;
import org.ontoenrich.core.TokenInfo;
import org.ontoenrich.core.LexicalEnvironment;
import org.ontoenrich.core.LexicalRegularity;

/**
 * This class represents a node of the graph model. A node is formed by and
 * identifier (the simplest is a word delimiter by spaces), an envirnoment (it 
 * refers to the concrete graph where it going to be include) and a set of edges
 * (it codifies the directed edges that connect this node with others). 
 * 
 * For instance, in the next example the labels are "type of type of glucose" and
 * "type of RNA". Then the nodes would be "type", "of", "glucose" and "RNA".
 * 
 */
public class Node {

    /** The lexical environment with the local graph. */
    private LexicalEnvironment lexicalEnviroment;
    
    /** Identifier of the node. */
    public String nodeIdentifier;
       
    /** Save information of each token */
    private HashMap<String, Set<TokenInfo>> tokenInformation;
    
    /** Information about the POS.TAGGER */
    private HashMap<String, HashSet<Label>> posTagInformation;
    
    /** This map indexes edges by the identifier of the destiny node. */
    private HashMap<String, Edge> mapOfEdges;
    
    /**
     * Unique constructor of the class that accept a referential environment and the 
     * identifier of the node. 
     * 
     * For example, the identifier of the node means as the simplest a word 
     * delimiter by spaces (" "); and in the example "type of DNA" it would be 
     * "type", "of" of "DNA". 
     * 
     * In general, an environment represent all the
     * labels of the same ontology, or the labels where it going to be make the
     * analysis of patterns.
     * 
     */
    public Node ( LexicalEnvironment enviroment, String idNode ) {
        
        // Preconditions.
        
        if ( (idNode == null ) || ( idNode.length() == 0 ) ) {
            throw new IllegalArgumentException ("The source node is null");           
        }
        
        // Creation of the node and its list of edges.
        
        this.nodeIdentifier = idNode;
        
        if ( mapOfEdges == null ) { mapOfEdges = new HashMap<String, Edge>(); }
        
        // Create the information about the pos-tagging
        if ( posTagInformation == null ) {  posTagInformation = new HashMap<String, HashSet<Label>>(); }
        
        // The referential environment is set and associate with this node.
        this.lexicalEnviroment = enviroment;
        
    }

    /**
     * Include an edge between a source node and destiny node. The edge belongs 
     * to source node, destiny node, label and index within the label (because 
     * the same edge could exist in the same label more than one time).
     * 
     * For example, the sentence 1 (it is identified with id=1, and its string
     * value could be recover from a manager) "type of type of glucose" has 4 
     * edges, but in a logical way they are only 3 because "type of" appears 
     * only once. Then the fist edge: this=node "type", idLabel="1", 
     * indexInLabel=0.
     * 
     */
    public void addEdge ( Node destinyNode, String idLabel, int indexInLabel ) {
        
        // To check if the edge exist, in other case the algorithm 
        // creates one, one or both. After, the algorithm registers this sentence
        // and index to the current edge. 
        Edge arista = mapOfEdges.get(destinyNode.nodeIdentifier);
        if ( arista == null ) { arista = new Edge(this.lexicalEnviroment, this, destinyNode); }
        arista.addFrase(idLabel, indexInLabel);

        // Register the edge as an edge of this node.
        mapOfEdges.put(destinyNode.nodeIdentifier, arista);
        
    }
    
    public Edge getEdgeByDestinyNode ( String idDestNode ) {
        
        return this.mapOfEdges.get(idDestNode);
        
    }
    
    /**
     * Return the set of ids of labels where the node plays the role of first node.
     * 
     */
    public Set<String> getIdsByFirstWord () {
    	HashSet<String> result = new HashSet<String>();
    	
    	for ( String nextNode : this.mapOfEdges.keySet() ) {
        
    		Edge edge = this.mapOfEdges.get(nextNode);
    		Set<String> id = edge.getLabelsFilteringByIndex(1);
    		if ( ( id != null) && ( id.size() > 0 ) ) {
    			result.addAll(id);
    		}
    		
    	}
        
    	return result;
    	
    }
    
    /**
     * Get ids of all the labels where this node appear...
     * 
     */
    public Set<String> getIds () {
        
    	HashSet<String> result = new HashSet<String>();
    	
    	for ( String nextNode : this.mapOfEdges.keySet() ) {
        
    		Edge edge = this.mapOfEdges.get(nextNode);
    		Set<String> id = edge.getLabels();
    		if ( ( id != null) && ( id.size() > 0 ) ) {
    			result.addAll(id);
    		}
    		
    	}
        
    	return result;
    	
    }

    /**
     * Search patterns of certain length where this node is the first element. The
     * length of the pattern could be specified. To demand a minimal number of 
     * repetition of the pattern could be possible specifying a minimal coverage
     * value in the execution of the method. By default it look for across all 
     * the labels available in the environment. 
     * 
     * Following with the first example, the search of patterns (length 2, minimal 
     * coverage 0) starting from node "type" would return "type of", that is 
     * repeated 3 times in sentences 1 and 2.
     * 
     * However, repeating the experiment varying the inputs (length 2, minimal 
     * coverage 4) and starting from node "type" would return an empty list 
     * because it is necessary the pattern to be repeated more than 4 times.
     * 
     */
    public LinkedList<LexicalRegularity> searchPatterns (int lengthOfPatterns, int minCoverageOfPatterns) {
    	
        // Call to the recursive method. 
        LinkedList<LexicalRegularity> managerResultados = searchPatterns_Recursive(null, "", null, lengthOfPatterns, minCoverageOfPatterns);
      
        // Return result, or empty list.
        if ( managerResultados != null ) { return managerResultados; } else { return new LinkedList<LexicalRegularity>(); }
        
    }
    
    protected LinkedList<LexicalRegularity> searchPatterns (List<String> moduleIds, int lengthOfPatterns, int minCoverageOfPatterns) throws Exception {

    	// Convert the modules to an object of type filter
        SolveInPatternSearch currentFilter = new SolveInPatternSearch(this.lexicalEnviroment, this.getAllLabels(moduleIds)); 
        
    	// Call to the recursive method. 
        LinkedList<LexicalRegularity> managerResultados = searchPatterns_Recursive(null, "", currentFilter, lengthOfPatterns, minCoverageOfPatterns);
      
        // Return result, or empty list.
        if ( managerResultados != null ) { return managerResultados; } else { return new LinkedList<LexicalRegularity>(); }
    }
    
    /**
     * Search one pattern which is composed by the edges restricted by the input
     * parameter. Following with the first example, the return value (starting 
     * from "type" and restrictiveEdges = "of") would be the pattern <"type of", 
     * sentences<1,2>>. In this example the variability is limited by the 
     * initial number of sentences, however in this method the search is 
     * restricted to certain labels instead of all of them.
     * 
     */
    protected LexicalRegularity searchPattern (LinkedList<String> prefixOfPatterns) throws Exception {

        // If prefixOfPatterns is empty, we return this node as a pattern
        if ( prefixOfPatterns.isEmpty() ) {
            return this.lexicalEnviroment.registerAPattern(nodeIdentifier, getAllLabels().getSetOfLabels());
        }
        
        // Call to the recursive method, and establish the length of patterns
        // equals to prefix to search exactly the specified pattern.
        LinkedList<LexicalRegularity> managerResultados = searchPatterns_Recursive(prefixOfPatterns, "", null, prefixOfPatterns.size()+1, 1);

        // Return null, or the pattern.
        if ( (managerResultados != null) && (managerResultados.size() != 0) ) {
        	return managerResultados.getFirst(); 
        } 
        else {
        	return null; 
        }
        
    }
    
    /**
     * Search patterns of length X that start by the nodes specified the list
     * of prefixes. The length of the pattern could be specified. To demand a 
     * minimal number of repetition of the pattern could be possible specifying 
     * a minimal coverage value in the execution of the method. If the length of 
     * the prefix is lower than the length of the search pattern, then it will
     * search in all nodes after reaching the limit.
     * 
     */
    protected LinkedList<LexicalRegularity> searchPatternsWithPrefix (LinkedList<String> prefixOfPatterns, int lengthOfPatterns, int minCoverageOfPatterns) throws Exception {

        // Call to the recursive method. 
        LinkedList<LexicalRegularity> managerResultados = searchPatterns_Recursive(prefixOfPatterns, "", null, lengthOfPatterns, minCoverageOfPatterns);
        
        // Return result, or empty list.
        if ( managerResultados != null ) {
        	return managerResultados; 
        } 
        else { 
        	return new LinkedList<LexicalRegularity>(); 
        }
        
    }
    
    /**
     * Return all the labels where this node appears. For example, sentence 1 
     * "type of "type of glucose" and sentence 2 "type of ADN". Then, this method 
     * return if the input is node "type": <sentence1, (1,3)> and <sentence2, (1)>. 
     * If the input is "of" returns: <sentence1, (2,4)> and <sentence2, (2)>.
     * 
     */
    private SolveInPatternSearch getAllLabels () {
            
        // Define the output variable.
        HashMap<String, SetOfIndex> result = new HashMap<String, SetOfIndex>();
        
        // The algorithm goes over the node's edges in order to bring together
        // the indexes of the same labels.
        for ( String strCurrentEdge : mapOfEdges.keySet() ) {
            Edge currentEdge = mapOfEdges.get(strCurrentEdge);
            for ( String idCurrentLabelCurrentEdge : currentEdge.indexesByIdLabels.keySet() ) {
                SetOfIndex currentSetOfIndexes = result.get(idCurrentLabelCurrentEdge);
                if ( currentSetOfIndexes == null ) {
                    currentSetOfIndexes = new SetOfIndex();
                    result.put(idCurrentLabelCurrentEdge, currentSetOfIndexes);
                }
                currentSetOfIndexes.addAll(currentEdge.indexesByIdLabels.get(idCurrentLabelCurrentEdge));
            }
        }
                
        return new SolveInPatternSearch(this.lexicalEnviroment, result);
        
    }
    
    private SolveInPatternSearch getAllLabels (List<String> moduleIds) {
            	
        // Define the output variable.
        HashMap<String, SetOfIndex> result = new HashMap<String, SetOfIndex>();
        
        // The algorithm goes over the node's edges in order to bring together
        // the indexes of the same labels.
        for ( String strCurrentEdge : mapOfEdges.keySet() ) {
            Edge currentEdge = mapOfEdges.get(strCurrentEdge);
            for ( String idCurrentLabelCurrentEdge : currentEdge.indexesByIdLabels.keySet() ) {
                SetOfIndex currentSetOfIndexes = result.get(idCurrentLabelCurrentEdge);
                if ( currentSetOfIndexes == null ) {
                    currentSetOfIndexes = new SetOfIndex();
                    result.put(idCurrentLabelCurrentEdge, currentSetOfIndexes);
                }
                currentSetOfIndexes.addAll(currentEdge.indexesByIdLabels.get(idCurrentLabelCurrentEdge));
            }
        }
        
        // Apply the filter with the ids
        List<String> keysToRemove = new ArrayList<String>();
        for ( String key : result.keySet() ) {
        	if ( ! moduleIds.contains(key) ) {
        		keysToRemove.add(key);
        	}
        }
        for ( String keyToRemove : keysToRemove ) {
        	result.remove(keyToRemove);
        }
        
        return new SolveInPatternSearch(this.lexicalEnviroment, result);
        
    }
    
    /**
     * Recursive algorithm in charge of searching the patterns from an initial node.
     * 
     */ 
    private LinkedList<LexicalRegularity> searchPatterns_Recursive ( LinkedList<String> prefixOfPatterns, String currentSolve, SolveInPatternSearch currentFilter, int lengthOfPatterns, int minCoverageOfPatterns ) {
        
        // This variable is defined because we should take it into account when
        // the advance in index is necessary... See the method 
        // 'reduceIndexAndLabelsToAdvance'.
        Boolean isStartNode = false;
        
        // INITIAL CASE: the first step is to create the current Filter including
        // all the labels where this node is present.
        if ( currentFilter == null ) {
            isStartNode = true;
            currentFilter = new SolveInPatternSearch(this.lexicalEnviroment, this.getAllLabels());
        }
        
        // PRUNE CASES:  there are plenty of prune cases, check the method for 
        // further details.
        if ( searchPatterns_Recursive_Prune(currentFilter, lengthOfPatterns, minCoverageOfPatterns) ) { 
        	return null; 
        }
        
        // BASE CASE: the length of pattern is 1 and current node appears in more
        // than 'minCoverageOfPatterns' labels. In other case, it would return null.
        if ( ( lengthOfPatterns == 1 ) && ( ! currentFilter.isEmpty() ) ) { 
        
            if ( this.getAllLabels().size() < minCoverageOfPatterns ) return null;
            
            LinkedList<LexicalRegularity> result = new LinkedList<LexicalRegularity>();
            currentSolve = currentSolve+" "+this.nodeIdentifier;

            LexicalRegularity currentPattern = this.lexicalEnviroment.registerAPattern(currentSolve, currentFilter.getSetOfLabels());

            // Add the pattern to the currentPattern
            if ( currentPattern != null ) result.add(currentPattern);
            return result;
        }
        
        // RECURSIVE CASE: the algorithm return patterns finds spreading the 
        // search through destination or guided destination edges. 
        LinkedList<LexicalRegularity> result = new LinkedList<LexicalRegularity>();
        Set<String> destinationEdges = null;
        
        if ( prefixOfPatterns == null ) { // ALGORITHM 1: destination edges...
            destinationEdges = this.mapOfEdges.keySet();
        }
        if ( prefixOfPatterns != null ) { // ALGORITHM 2: guided destination edges...
            destinationEdges = new HashSet<String>();
            destinationEdges.add(prefixOfPatterns.removeFirst());
        }
        
        // The algorithm covers all the edges depending on the selected algorithm.
        for ( String idCurrentEdge : destinationEdges ) {
            Edge currentEdge = mapOfEdges.get(idCurrentEdge);
                       
            SolveInPatternSearch historiaParcial = reduceIndexAndLabelsToAdvance(isStartNode, currentFilter, currentEdge.indexesByIdLabels);

            if ( !historiaParcial.isEmpty() ) {
                // Control the guide of edges. In case that this is distinct to 
                // null and empty means that the prefix has been covered so it
                // is necessary to call the recursive methods with null in order
                // to continue searching patterns through the rest of edges.
                if ( ( prefixOfPatterns != null ) && ( prefixOfPatterns.size() == 0 ) ) { prefixOfPatterns = null; }
                
                // Invocation to recursive method.
                LinkedList<LexicalRegularity> recursivePatterns = currentEdge.destinationNode.searchPatterns_Recursive(prefixOfPatterns, currentSolve+" "+this.nodeIdentifier, historiaParcial, lengthOfPatterns-1, minCoverageOfPatterns);
                if ( recursivePatterns != null ) { result.addAll(recursivePatterns); }
            }    
        }
        return result;   
    }
    
    /**
     * Return if the search across current branch must be prune or not. The conditions
     * to prune are: current filter is empty, current node is null or repetitions 
     * of current filter is less than minimal coverage.
     * 
     */
    private Boolean searchPatterns_Recursive_Prune ( SolveInPatternSearch currentFilter, int lengthOfPatterns, int minCoverageOfPatterns ) {

        // CASE 1: if current solve is empty or one, then it is impossible to find 
        // more repetitions.
        if ( currentFilter.size() < minCoverageOfPatterns ) { return true; }
        
        // CASE 2: if current node is "null", as length of the pattern is greater
        // than 0 and I have not more edges there is zero repetitions.
        if ( nodeIdentifier.compareTo("null") == 0 ) { return true; }
        
        // CASE 3: if current solve is under the minimal compulsory coverage the
        // search will be prune.
        //if ( currentFilter.size() < minCoverageOfPatterns ) { return true; }
               
        // CASE 4: if length of pattern is zero, the algorithm prunes.
        if ( lengthOfPatterns <= 0 ) { return true; }
        
        // Other situations are not prunes and it return false.
        
        return false;
        
    }
    
    // DEFINE METHODS TO CONTROL THE CURRENT HISTORY IN A CLASS: 
        
    /**
     * Check if an index within a label is greater than at least one of 
     * the register by this object. In this case, the algorithm could continue 
     * forward and search patterns.
     * 
     */
    private boolean checkForwardCondition ( Boolean isSpecialCase, HashMap<String, SetOfIndex> indexesByIdLabels, String idCurrentLabel, Integer currentIndexToCheck ) {
        
        HashSet<Integer> currentIndexes = indexesByIdLabels.get(idCurrentLabel);
        
        // If current labels does not exists the condition will be false.
        if ( currentIndexes == null ) { return false; }
        
        // Cover all the indexes checking if at least one of them achieves the 
        // condition.
        for ( Integer currentIndex : currentIndexes ) {
            if ( ( isSpecialCase ) && ( currentIndexToCheck == currentIndex ) ) { return true; }
            if ( ( currentIndexToCheck - 1 ) == currentIndex ) { return true; }
        }

        // If none of them achieve the condition, it will return false.
        return false;
        
    }

    /**
     * Reduce indexes from the labels to represent an advance in the search of
     * the solve. For example, it is supposed that Sentence 1 = "type of type of
     * DNA" and Sentence 2 = "type of glucose". Then if the algorithm started in
     * "type", current history is [type of, [Sent1, Ind: 1, 3] , [Sent2, Ind: 1] 
     * and labels appearance next are are ind 2 the reduction will be [type of, 
     * [Sent1, Ind: 3] ]. Thus, the algorithm could advance later preventing
     * to be trapped in a loop (because of the repetitions of words in the same
     * label.
     * 
     */
    private SolveInPatternSearch reduceIndexAndLabelsToAdvance ( Boolean isSpecialCase, HashMap<String, SetOfIndex> currentIndexesByIdLabels, HashMap<String, SetOfIndex> labelsAppearanceNext ) {
        
        // We define a set of labels and index that will restrict the current.
        HashMap<String, SetOfIndex> result = new HashMap<String, SetOfIndex>();

        // Check forward conditions for all labels adding those that fit to it... 
        // (if new labels are empty the returned history will be empty).
        for ( String idLabelNext : labelsAppearanceNext.keySet() ) { 
            for ( Integer currentIndexWithinLabel : labelsAppearanceNext.get(idLabelNext)) {
                if ( checkForwardCondition(isSpecialCase, currentIndexesByIdLabels, idLabelNext, currentIndexWithinLabel) ) { 
                        if ( ! result.containsKey(idLabelNext) ) result.put(idLabelNext, new SetOfIndex());
                        result.get(idLabelNext).add(currentIndexWithinLabel);
                    }
                }
        }
            
        // Associate current history with new set of labels and indexes.
        return new SolveInPatternSearch(this.lexicalEnviroment, result);
          
    }   
    
    public void registerPosTaggInformation (String postag, Label label ) {
    	if ( posTagInformation != null ) {
    		HashSet<Label> setLab = posTagInformation.get(postag);
    		if ( setLab == null ) {
    			setLab = new HashSet<Label>();
    			posTagInformation.put(postag, setLab);
    		}
    		setLab.add(label);
    	}
    }
    
    public HashMap<String, Set<TokenInfo>> getTokenInformation() {
		return tokenInformation;
	}
    
    public void addTokenInfor (TokenInfo tokenInfo, Label label) {
    	if ( tokenInformation == null ) {
    		tokenInformation = new HashMap<String, Set<TokenInfo>>();
    	}
    	// Check if this already exists
    	Set<TokenInfo> s = tokenInformation.get(label.getIdLabel());
    	if ( s == null ) {
    		s = new HashSet<TokenInfo>();
    		tokenInformation.put(label.getIdLabel(), s);
    	}
    	s.add(tokenInfo);
    	//tokenInformation.put(label.getIdLabel(), tokenInfo);
    }
    
    public HashMap<String, HashSet<Label>> getPosTagInformation() {
		return posTagInformation;
	}
    
}


/**
 * This class is used to follow the repetitions of a pattern, and it is a class
 * in order to avoid confuse in algorithms using directly the notion of HashMap. 
 * As the same pattern could appear repeated in the same label, the algorithm of
 * detection of patterns is quite complex. Above all, in the sense of control 
 * the index of repetitions within the same labels. For this reason, it is 
 * defined this class that try to free to object Nodes of codifying behaviors 
 * relation to the maintenance of index and discover of patterns.
 * 
 */
class SolveInPatternSearch extends HashMap<String, SetOfIndex> {

	private static final long serialVersionUID = -401030119840264811L;

	/** The lexical environment with the local graph. */
    private LexicalEnvironment lexicalEnviroment;
    
    protected SolveInPatternSearch ( LexicalEnvironment enviroment, HashMap<String, SetOfIndex> idLabelIndexes ) {
        super(idLabelIndexes);
        this.lexicalEnviroment = enviroment;
    }
    
    protected HashSet<Label> getSetOfLabels () {
        
        HashSet<Label> result = new HashSet<Label>();
        
        for ( String idCurrentLabel : this.keySet() ) {
            
            result.add(this.lexicalEnviroment.getLabelById(idCurrentLabel));
            
        }
     
        return result;
        
    }
}

/**
 * This class pretends to ease the readability of the code. Itself does not
 * add new functionality.
 */
class SetOfIndex extends HashSet<Integer>  {

	private static final long serialVersionUID = -1156613708726338503L; 
    
}